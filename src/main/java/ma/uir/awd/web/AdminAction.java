package ma.uir.awd.web;

import ma.uir.awd.metier.AdministrationMetierImpl;
import ma.uir.awd.metier.IAdministrationMetier;
import ma.uir.awd.metier.IStatistiquesMetier;
import ma.uir.awd.metier.ILocationMetier;
import ma.uir.awd.metier.IUtilisateurMetier;
import ma.uir.awd.metier.LigneLocation;
import ma.uir.awd.metier.LocationMetierImpl;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.StatistiquesMetierImpl;
import ma.uir.awd.metier.UtilisateurMetierImpl;
import ma.uir.awd.model.Administrateur;
import ma.uir.awd.model.Agent;
import ma.uir.awd.model.Categorie;
import ma.uir.awd.model.Client;
import ma.uir.awd.model.Parametres;
import ma.uir.awd.model.StatutLocation;
import ma.uir.awd.model.Utilisateur;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Administrateur : tableau de bord, comptes, paramètres, catégories. */
public class AdminAction extends BaseAction {

    private static final int MAX_LIGNES = 200;

    private final IStatistiquesMetier statistiquesMetier = new StatistiquesMetierImpl();
    private final IUtilisateurMetier utilisateurMetier = new UtilisateurMetierImpl();
    private final IAdministrationMetier administrationMetier = new AdministrationMetierImpl();
    private final ILocationMetier locationMetier = new LocationMetierImpl();

    // Tableau de bord
    private Integer annee;
    private Map<String, Double> revenuParMois = Collections.emptyMap();
    private Map<String, Double> revenuParCategorie = Collections.emptyMap();
    private Map<String, Long> vehiculesParStatut = Collections.emptyMap();
    private double revenuMax;
    private double totalAnnee;

    // Utilisateurs
    private String filtreRole = ROLE_AGENT;
    private String recherche;
    private List<Ligne> utilisateurs = Collections.emptyList();
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String matricule;
    private String motDePasse;
    private String typeCompte = ROLE_AGENT;   // création : AGENT ou ADMIN
    private String roleUtilisateur;          // page de modification
    private Boolean actifUtilisateur;
    private long historiqueUtilisateur;

    // Paramètres
    private String tauxTva;
    private String tauxPenaliteRetard;
    private String delaiGrace;
    private String maxReservationsEnCours;

    // Catégories
    private List<Categorie> categories = Collections.emptyList();
    private String libelle;
    private String description;
    private Map<Long, Long> vehiculesParCategorie = Collections.emptyMap();

    // Toutes les locations
    private static final int MAX_LOCATIONS = 300;
    private String filtreStatut;
    private List<LigneLocation> locations = Collections.emptyList();

    // ================================================================ Tableau de bord

    public String tableauDeBord() {
        if (annee == null) {
            annee = LocalDate.now().getYear();
        }
        revenuParMois = statistiquesMetier.revenuParMois(annee);
        revenuParCategorie = statistiquesMetier.revenuParCategorie(
                LocalDate.of(annee, 1, 1), LocalDate.of(annee + 1, 1, 1));
        vehiculesParStatut = statistiquesMetier.vehiculesParStatut();
        revenuMax = revenuParMois.values().stream().mapToDouble(Double::doubleValue).max().orElse(0);
        totalAnnee = revenuParMois.values().stream().mapToDouble(Double::doubleValue).sum();
        return SUCCESS;
    }

    /** Largeur (en %) de la barre d'un mois dans le graphique. */
    public Map<String, Long> getLargeursBarres() {
        Map<String, Long> largeurs = new LinkedHashMap<>();
        revenuParMois.forEach((mois, montant) ->
                largeurs.put(mois, revenuMax == 0 ? 0 : Math.round(100 * montant / revenuMax)));
        return largeurs;
    }

    // ================================================================ Utilisateurs

    public String utilisateurs() {
        List<Ligne> lignes = new ArrayList<>();
        String texte = recherche == null ? "" : recherche.trim().toLowerCase();
        for (Utilisateur u : utilisateurMetier.lister()) {
            String role = LoginAction.roleDe(u);
            boolean bonRole = "TOUS".equals(filtreRole) || role.equals(filtreRole);
            boolean bonTexte = texte.isEmpty() || u.getEmail().contains(texte)
                    || u.getNomComplet().toLowerCase().contains(texte);
            if (bonRole && bonTexte && lignes.size() < MAX_LIGNES) {
                lignes.add(new Ligne(u, role));
            }
        }
        utilisateurs = lignes;
        return SUCCESS;
    }

    /** Création d'un compte agent ou administrateur (les clients s'inscrivent eux-mêmes). */
    public String creerAgent() {
        try {
            Utilisateur u;
            if (ROLE_ADMIN.equals(typeCompte)) {
                u = new Administrateur();
            } else {
                if (vide(matricule)) {
                    throw new MetierException("Le matricule est obligatoire pour un agent.");
                }
                Agent a = new Agent();
                a.setMatricule(matricule.trim().toUpperCase());
                u = a;
            }
            u.setNom(nom);
            u.setPrenom(prenom);
            u.setEmail(email);
            u.setTelephone(telephone);
            utilisateurMetier.creer(u, motDePasse);
            flash((u instanceof Agent ? "Agent " : "Administrateur ") + u.getNomComplet() + " créé.");
            return SUCCESS;
        } catch (MetierException e) {
            addActionError(e.getMessage());
            utilisateurs();
            return INPUT;
        }
    }

    public String desactiver() {
        try {
            if (id != null && id.equals(utilisateurId())) {
                throw new MetierException("Vous ne pouvez pas désactiver votre propre compte.");
            }
            utilisateurMetier.supprimer(id);
            flash("Compte désactivé.");
        } catch (MetierException e) {
            flash("Erreur : " + e.getMessage());
        }
        return SUCCESS;
    }

    public String reactiver() {
        try {
            Utilisateur u = utilisateurMetier.trouver(id);
            u.setActif(Boolean.TRUE);
            utilisateurMetier.modifier(u);
            flash("Compte réactivé.");
        } catch (MetierException e) {
            flash("Erreur : " + e.getMessage());
        }
        return SUCCESS;
    }

    /** Page de modification d'un compte (GET). */
    public String utilisateur() {
        Utilisateur u = utilisateurMetier.trouver(id);
        nom = u.getNom();
        prenom = u.getPrenom();
        email = u.getEmail();
        telephone = u.getTelephone();
        matricule = u instanceof Agent ? ((Agent) u).getMatricule() : null;
        roleUtilisateur = LoginAction.roleDe(u);
        actifUtilisateur = u.getActif();
        historiqueUtilisateur = utilisateurMetier.historique(id);
        return INPUT;
    }

    public String modifierUtilisateur() {
        try {
            verifierRequeteSecurisee();
            Utilisateur existant = utilisateurMetier.trouver(id);
            Utilisateur u;
            if (existant instanceof Agent) {
                Agent a = new Agent();
                a.setMatricule(matricule);
                u = a;
            } else if (existant instanceof Client) {
                u = new Client();
            } else {
                u = new Administrateur();
            }
            u.setId(id);
            u.setNom(nom);
            u.setPrenom(prenom);
            u.setEmail(email);
            u.setTelephone(telephone);
            u.setActif(existant.getActif());   // l'état actif se change avec Désactiver / Réactiver
            utilisateurMetier.modifier(u);
            if (!vide(motDePasse)) {
                utilisateurMetier.changerMotDePasse(id, motDePasse);
            }
            flash("Compte de " + u.getNomComplet() + " modifié" + (vide(motDePasse) ? "." : " (nouveau mot de passe)."));
            return SUCCESS;
        } catch (MetierException e) {
            flash("Erreur : " + e.getMessage());
            return "fiche";
        }
    }

    /** Suppression définitive (POST + jeton) : seulement pour un compte sans historique. */
    public String supprimerUtilisateur() {
        try {
            verifierRequeteSecurisee();
            Utilisateur u = utilisateurMetier.trouver(id);
            utilisateurMetier.supprimerDefinitivement(id, utilisateurId());
            flash("Compte de " + u.getNomComplet() + " supprimé définitivement.");
            return SUCCESS;
        } catch (MetierException e) {
            flash("Erreur : " + e.getMessage());
            return "fiche";
        }
    }

    // ================================================================ Toutes les locations

    public String locations() {
        StatutLocation statut = null;
        if (!vide(filtreStatut)) {
            try {
                statut = StatutLocation.valueOf(filtreStatut);
            } catch (IllegalArgumentException e) {
                filtreStatut = null;
            }
        }
        locations = locationMetier.toutesLesLocations(statut, MAX_LOCATIONS);
        return SUCCESS;
    }

    public StatutLocation[] getStatutsLocation() { return StatutLocation.values(); }

    // ================================================================ Paramètres

    public String parametres() {
        Parametres p = administrationMetier.parametres();
        tauxTva = p.getTauxTva().stripTrailingZeros().toPlainString();
        tauxPenaliteRetard = p.getTauxPenaliteRetard().stripTrailingZeros().toPlainString();
        delaiGrace = String.valueOf(p.getDelaiGrace());
        maxReservationsEnCours = String.valueOf(p.getMaxReservationsEnCours());
        return INPUT;
    }

    public String enregistrerParametres() {
        try {
            administrationMetier.modifierParametres(decimal(tauxTva, "TVA"),
                    decimal(tauxPenaliteRetard, "pénalité"), entier(delaiGrace, "délai de grâce"),
                    entier(maxReservationsEnCours, "réservations maximum"));
            flash("Paramètres enregistrés.");
            return SUCCESS;
        } catch (MetierException e) {
            return erreur(e, INPUT);
        }
    }

    // ================================================================ Catégories

    public String categories() {
        categories = administrationMetier.categories();
        vehiculesParCategorie = administrationMetier.nombreVehiculesParCategorie();
        return SUCCESS;
    }

    public String modifierCategorie() {
        try {
            verifierRequeteSecurisee();
            administrationMetier.modifierCategorie(id, libelle, description);
            flash("Catégorie modifiée.");
        } catch (MetierException e) {
            flash("Erreur : " + e.getMessage());
        }
        return SUCCESS;
    }

    public String supprimerCategorie() {
        try {
            verifierRequeteSecurisee();
            administrationMetier.supprimerCategorie(id);
            flash("Catégorie supprimée.");
        } catch (MetierException e) {
            flash("Erreur : " + e.getMessage());
        }
        return SUCCESS;
    }

    public String ajouterCategorie() {
        try {
            administrationMetier.ajouterCategorie(libelle, description);
            flash("Catégorie ajoutée.");
            return SUCCESS;
        } catch (MetierException e) {
            addActionError(e.getMessage());
            categories();
            return INPUT;
        }
    }

    /** Ligne du tableau des utilisateurs. */
    public static class Ligne {
        private final Utilisateur utilisateur;
        private final String role;

        Ligne(Utilisateur utilisateur, String role) {
            this.utilisateur = utilisateur;
            this.role = role;
        }

        public Utilisateur getUtilisateur() { return utilisateur; }
        public String getRole() { return role; }
    }

    public Integer getAnnee() { return annee; }
    public void setAnnee(Integer annee) { this.annee = annee; }
    public Map<String, Double> getRevenuParMois() { return revenuParMois; }
    public Map<String, Double> getRevenuParCategorie() { return revenuParCategorie; }
    public Map<String, Long> getVehiculesParStatut() { return vehiculesParStatut; }
    public double getTotalAnnee() { return totalAnnee; }
    public String getFiltreRole() { return filtreRole; }
    public void setFiltreRole(String filtreRole) { this.filtreRole = filtreRole; }
    public String getRecherche() { return recherche; }
    public void setRecherche(String recherche) { this.recherche = recherche; }
    public List<Ligne> getUtilisateurs() { return utilisateurs; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public String getTauxTva() { return tauxTva; }
    public void setTauxTva(String tauxTva) { this.tauxTva = tauxTva; }
    public String getTauxPenaliteRetard() { return tauxPenaliteRetard; }
    public void setTauxPenaliteRetard(String tauxPenaliteRetard) { this.tauxPenaliteRetard = tauxPenaliteRetard; }
    public String getDelaiGrace() { return delaiGrace; }
    public void setDelaiGrace(String delaiGrace) { this.delaiGrace = delaiGrace; }
    public String getMaxReservationsEnCours() { return maxReservationsEnCours; }
    public void setMaxReservationsEnCours(String maxReservationsEnCours) { this.maxReservationsEnCours = maxReservationsEnCours; }
    public List<Categorie> getCategories() { return categories; }
    public Map<Long, Long> getVehiculesParCategorie() { return vehiculesParCategorie; }
    public String getTypeCompte() { return typeCompte; }
    public void setTypeCompte(String typeCompte) { this.typeCompte = typeCompte; }
    public String getRoleUtilisateur() { return roleUtilisateur; }
    public Boolean getActifUtilisateur() { return actifUtilisateur; }
    public long getHistoriqueUtilisateur() { return historiqueUtilisateur; }
    public String getFiltreStatut() { return filtreStatut; }
    public void setFiltreStatut(String filtreStatut) { this.filtreStatut = filtreStatut; }
    public List<LigneLocation> getLocations() { return locations; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
