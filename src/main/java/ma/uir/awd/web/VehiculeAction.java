package ma.uir.awd.web;

import ma.uir.awd.metier.AdministrationMetierImpl;
import ma.uir.awd.metier.IAdministrationMetier;
import ma.uir.awd.metier.IVehiculeMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.StockagePhotos;
import ma.uir.awd.metier.VehiculeMetierImpl;
import ma.uir.awd.model.Categorie;
import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.Maintenance;
import ma.uir.awd.model.TypeBoite;
import ma.uir.awd.model.TypeCarburant;
import ma.uir.awd.model.TypeMaintenance;
import ma.uir.awd.model.Vehicule;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Client : recherche de véhicules disponibles.
 * Agent  : gestion de la flotte et des maintenances.
 */
public class VehiculeAction extends BaseAction {

    private final IVehiculeMetier vehiculeMetier = new VehiculeMetierImpl();
    private final IAdministrationMetier administrationMetier = new AdministrationMetierImpl();

    // Recherche (client)
    private String dateDebut;
    private String dateFin;
    private String categorieId;
    private String carburant;
    private String boite;
    private String prixMin;
    private String prixMax;

    // Formulaire véhicule (agent)
    private Long id;
    private String marque;
    private String modele;
    private String immatriculation;
    private String nbPlaces;
    private String tarifJournalier;
    private String kilometrage;

    // Photo envoyée par le formulaire (intercepteur fileUpload de Struts)
    private File photo;
    private String photoContentType;
    private String photoFileName;

    // Suppression sécurisée
    private String confirmation;
    private String motifRefus;
    private long nombreReservations;

    // Photo renvoyée au navigateur (résultat « stream »)
    private InputStream fluxPhoto;
    private String typePhoto;

    // Maintenance (agent)
    private Long idMaintenance;
    private String typeMaintenance;
    private String debutMaintenance;
    private String finMaintenance;
    private String cout;
    private String description;

    // Données affichées
    private List<Vehicule> vehicules = Collections.emptyList();
    private List<Categorie> categories = Collections.emptyList();
    private List<Maintenance> maintenances = Collections.emptyList();
    private Vehicule vehicule;

    // ================================================================ Client

    public String recherche() {
        categories = administrationMetier.categories();
        if (vide(dateDebut) && vide(dateFin)) {
            // Valeurs proposées : demain, pour 3 jours
            dateDebut = LocalDate.now().plusDays(1).toString();
            dateFin = LocalDate.now().plusDays(4).toString();
        }
        try {
            CritereRecherche c = new CritereRecherche();
            c.setDateDebut(date(dateDebut, "date de début"));
            c.setDateFin(date(dateFin, "date de fin"));
            c.setCategorieId(entierLong(categorieId, "catégorie"));
            c.setCarburant(vide(carburant) ? null : TypeCarburant.valueOf(carburant));
            c.setBoite(vide(boite) ? null : TypeBoite.valueOf(boite));
            c.setPrixMin(decimal(prixMin, "prix minimum"));
            c.setPrixMax(decimal(prixMax, "prix maximum"));
            if (c.getPrixMin() != null && c.getPrixMax() != null && c.getPrixMin().compareTo(c.getPrixMax()) > 0) {
                throw new MetierException("Le prix minimum doit être inférieur ou égal au prix maximum.");
            }
            vehicules = vehiculeMetier.rechercher(c);
            return SUCCESS;
        } catch (MetierException e) {
            return erreur(e, SUCCESS);
        }
    }

    // ================================================================ Agent : flotte

    public String flotte() {
        vehicules = vehiculeMetier.rechercher(null);
        return SUCCESS;
    }

    public String formulaire() {
        categories = administrationMetier.categories();
        if (id != null) {
            vehicule = chargerAvecCategorie(id);
            remplirChamps(vehicule);
        }
        return INPUT;
    }

    public String enregistrer() {
        try {
            Vehicule v = new Vehicule();
            v.setId(id);
            Categorie c = new Categorie();
            c.setId(entierLong(categorieId, "catégorie"));
            v.setCategorie(c.getId() == null ? null : c);
            v.setMarque(marque);
            v.setModele(modele);
            v.setImmatriculation(immatriculation);
            v.setCarburant(vide(carburant) ? null : TypeCarburant.valueOf(carburant));
            v.setBoiteVitesse(vide(boite) ? null : TypeBoite.valueOf(boite));
            v.setNbPlaces(entier(nbPlaces, "nombre de places"));
            v.setTarifJournalier(decimal(tarifJournalier, "tarif journalier"));
            v.setKilometrage(entier(kilometrage, "kilométrage"));
            Vehicule enregistre;
            boolean nouveau = (id == null);
            if (nouveau) {
                enregistre = vehiculeMetier.ajouter(v);
                id = enregistre.getId();
            } else {
                enregistre = vehiculeMetier.modifier(v);
            }
            String message = (nouveau ? "Véhicule ajouté : " : "Véhicule modifié : ")
                    + enregistre.getMarque() + " " + enregistre.getModele() + ".";
            if (photo != null) {
                try {
                    vehiculeMetier.enregistrerPhoto(id, photo);
                    message += " Photo enregistrée.";
                } catch (MetierException e) {
                    // Le véhicule est enregistré : on signale seulement le problème de photo
                    flash("Erreur : " + message + " Photo refusée : " + e.getMessage());
                    return SUCCESS;
                }
            }
            flash(message);
            return SUCCESS;
        } catch (MetierException e) {
            categories = administrationMetier.categories();
            if (id != null) {
                vehicule = chargerAvecCategorie(id);
            }
            return erreur(e, INPUT);
        }
    }

    /** Page de confirmation (GET) : rien n'est supprimé ici. */
    public String confirmerSuppression() {
        vehicule = chargerAvecCategorie(id);
        motifRefus = vehiculeMetier.motifRefusSuppression(id);
        nombreReservations = vehiculeMetier.nombreReservations(id);
        return INPUT;
    }

    /**
     * Suppression sécurisée : rôle AGENT (intercepteur), POST + jeton anti-CSRF,
     * immatriculation retapée, puis règles métier (pas loué, aucun historique).
     */
    public String supprimer() {
        try {
            verifierRequeteSecurisee();
            Vehicule v = vehiculeMetier.trouver(id);
            vehiculeMetier.supprimer(id, confirmation);
            flash("Véhicule supprimé : " + v.getLibelle() + ".");
            return SUCCESS;
        } catch (MetierException e) {
            flash("Erreur : " + e.getMessage());
            return "confirmation";
        }
    }

    // ================================================================ Photo (tous les rôles connectés)

    /**
     * Envoie la photo du véhicule. S'il n'en a pas, envoie une image SVG
     * générée qui affiche le nom du véhicule (marque, modèle, carburant, boîte, places).
     */
    public String photoVehicule() {
        File fichier = vehiculeMetier.fichierPhoto(id);
        if (fichier != null) {
            try {
                fluxPhoto = new FileInputStream(fichier);
                typePhoto = StockagePhotos.typeMime(fichier.getName());
                return "image";
            } catch (FileNotFoundException e) {
                // on enverra l'image générée
            }
        }
        Vehicule v = vehiculeMetier.trouver(id);
        fluxPhoto = new ByteArrayInputStream(imageParDefaut(v).getBytes(StandardCharsets.UTF_8));
        typePhoto = "image/svg+xml;charset=UTF-8";
        return "image";
    }

    private static String imageParDefaut(Vehicule v) {
        String nom = echapper(v.getMarque() + " " + v.getModele());
        String detail = echapper(v.getCarburant() + " · " + v.getBoiteVitesse() + " · " + v.getNbPlaces() + " places");
        return "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 640 360'>"
                + "<rect width='640' height='360' fill='#eef2f8'/>"
                // silhouette de voiture
                + "<g fill='#c4cedd'>"
                + "<path d='M150 215 L190 150 Q200 135 220 135 L410 135 Q432 135 446 150 L500 205 L530 212 Q552 218 552 240 L552 262 L88 262 L88 238 Q88 220 108 217 Z'/>"
                + "</g>"
                + "<g fill='#8a97ab'><circle cx='190' cy='262' r='34'/><circle cx='460' cy='262' r='34'/></g>"
                + "<g fill='#eef2f8'><circle cx='190' cy='262' r='14'/><circle cx='460' cy='262' r='14'/>"
                + "<path d='M214 160 L300 160 L300 205 L188 205 Z'/><path d='M318 160 L404 160 L450 205 L318 205 Z'/></g>"
                + "<text x='320' y='62' text-anchor='middle' font-family='Segoe UI, Arial, sans-serif' "
                + "font-size='34' font-weight='700' fill='#1d2939'>" + nom + "</text>"
                + "<text x='320' y='98' text-anchor='middle' font-family='Segoe UI, Arial, sans-serif' "
                + "font-size='18' fill='#667085'>" + detail + "</text>"
                + "<text x='320' y='335' text-anchor='middle' font-family='Segoe UI, Arial, sans-serif' "
                + "font-size='14' fill='#98a2b3'>Photo non disponible</text>"
                + "</svg>";
    }

    private static String echapper(String texte) {
        return texte.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("'", "&#39;").replace("\"", "&quot;");
    }

    /** Véhicule avec sa catégorie chargée (JOIN FETCH dans rechercher()). */
    private Vehicule chargerAvecCategorie(Long idVehicule) {
        return vehiculeMetier.rechercher(null).stream()
                .filter(v -> v.getId().equals(idVehicule))
                .findFirst()
                .orElseThrow(() -> new MetierException("Véhicule introuvable."));
    }

    // ================================================================ Agent : maintenance

    public String maintenances() {
        vehicule = vehiculeMetier.trouver(id);
        maintenances = vehiculeMetier.historiqueMaintenance(id);
        if (vide(debutMaintenance)) {
            debutMaintenance = LocalDate.now().toString();
        }
        return SUCCESS;
    }

    public String mettreEnMaintenance() {
        try {
            Maintenance m = new Maintenance();
            m.setType(vide(typeMaintenance) ? null : TypeMaintenance.valueOf(typeMaintenance));
            m.setDateDebut(date(debutMaintenance, "début"));
            m.setDateFin(date(finMaintenance, "fin"));
            m.setCout(decimal(cout, "coût"));
            m.setDescription(description);
            vehiculeMetier.mettreEnMaintenance(id, m);
            flash("Maintenance enregistrée.");
            return SUCCESS;
        } catch (MetierException e) {
            addActionError(e.getMessage());
            maintenances();
            return INPUT;
        }
    }

    public String terminerMaintenance() {
        try {
            vehiculeMetier.terminerMaintenance(idMaintenance);
            flash("Maintenance terminée : le véhicule est de nouveau disponible.");
        } catch (MetierException e) {
            flash("Erreur : " + e.getMessage());
        }
        return SUCCESS;
    }

    private void remplirChamps(Vehicule v) {
        categorieId = String.valueOf(v.getCategorie().getId());
        marque = v.getMarque();
        modele = v.getModele();
        immatriculation = v.getImmatriculation();
        carburant = v.getCarburant().name();
        boite = v.getBoiteVitesse().name();
        nbPlaces = String.valueOf(v.getNbPlaces());
        tarifJournalier = v.getTarifJournalier().toPlainString();
        kilometrage = String.valueOf(v.getKilometrage());
    }

    // Listes pour les menus déroulants
    public TypeCarburant[] getCarburants() { return TypeCarburant.values(); }
    public TypeBoite[] getBoites() { return TypeBoite.values(); }
    public TypeMaintenance[] getTypesMaintenance() { return TypeMaintenance.values(); }

    public List<Vehicule> getVehicules() { return vehicules; }
    public List<Categorie> getCategories() { return categories; }
    public List<Maintenance> getMaintenances() { return maintenances; }
    public Vehicule getVehicule() { return vehicule; }

    public String getDateDebut() { return dateDebut; }
    public void setDateDebut(String dateDebut) { this.dateDebut = dateDebut; }
    public String getDateFin() { return dateFin; }
    public void setDateFin(String dateFin) { this.dateFin = dateFin; }
    public String getCategorieId() { return categorieId; }
    public void setCategorieId(String categorieId) { this.categorieId = categorieId; }
    public String getCarburant() { return carburant; }
    public void setCarburant(String carburant) { this.carburant = carburant; }
    public String getBoite() { return boite; }
    public void setBoite(String boite) { this.boite = boite; }
    public String getPrixMin() { return prixMin; }
    public void setPrixMin(String prixMin) { this.prixMin = prixMin; }
    public String getPrixMax() { return prixMax; }
    public void setPrixMax(String prixMax) { this.prixMax = prixMax; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }
    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }
    public String getNbPlaces() { return nbPlaces; }
    public void setNbPlaces(String nbPlaces) { this.nbPlaces = nbPlaces; }
    public String getTarifJournalier() { return tarifJournalier; }
    public void setTarifJournalier(String tarifJournalier) { this.tarifJournalier = tarifJournalier; }
    public String getKilometrage() { return kilometrage; }
    public void setKilometrage(String kilometrage) { this.kilometrage = kilometrage; }
    public Long getIdMaintenance() { return idMaintenance; }
    public void setIdMaintenance(Long idMaintenance) { this.idMaintenance = idMaintenance; }
    public String getTypeMaintenance() { return typeMaintenance; }
    public void setTypeMaintenance(String typeMaintenance) { this.typeMaintenance = typeMaintenance; }
    public String getDebutMaintenance() { return debutMaintenance; }
    public void setDebutMaintenance(String debutMaintenance) { this.debutMaintenance = debutMaintenance; }
    public String getFinMaintenance() { return finMaintenance; }
    public void setFinMaintenance(String finMaintenance) { this.finMaintenance = finMaintenance; }
    public String getCout() { return cout; }
    public void setCout(String cout) { this.cout = cout; }
    public String getDescription() { return description; }
    public void setPhoto(File photo) { this.photo = photo; }
    public void setPhotoContentType(String photoContentType) { this.photoContentType = photoContentType; }
    public void setPhotoFileName(String photoFileName) { this.photoFileName = photoFileName; }
    public String getConfirmation() { return confirmation; }
    public void setConfirmation(String confirmation) { this.confirmation = confirmation; }
    public String getMotifRefus() { return motifRefus; }
    public long getNombreReservations() { return nombreReservations; }
    public InputStream getFluxPhoto() { return fluxPhoto; }
    public String getTypePhoto() { return typePhoto; }
    public void setDescription(String description) { this.description = description; }
}
