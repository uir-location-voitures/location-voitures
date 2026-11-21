package ma.uir.awd.web;

import ma.uir.awd.metier.AuthMetierImpl;
import ma.uir.awd.metier.IAuthMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.model.Administrateur;
import ma.uir.awd.model.Agent;
import ma.uir.awd.model.Client;
import ma.uir.awd.model.Utilisateur;

/** Espace public : connexion, inscription, déconnexion. */
public class LoginAction extends BaseAction {

    private final IAuthMetier authMetier = new AuthMetierImpl();

    // Champs des formulaires
    private String email;
    private String motDePasse;
    private String nom;
    private String prenom;
    private String telephone;
    private String numeroPermis;
    private String datePermis;
    private String dateNaissance;
    private String adresse;

    /** Affiche le formulaire de connexion (ou l'accueil si déjà connecté). */
    @Override
    public String execute() {
        return utilisateurId() != null ? accueilSelonRole() : INPUT;
    }

    public String connexion() {
        try {
            Utilisateur u = authMetier.authentifier(email, motDePasse);
            session().put(SESSION_ID, u.getId());
            session().put(SESSION_NOM, u.getNomComplet());
            session().put(SESSION_ROLE, roleDe(u));
            return accueilSelonRole();
        } catch (MetierException e) {
            return erreur(e, INPUT);
        }
    }

    public String deconnexion() {
        session().clear();
        flash("Vous êtes déconnecté.");
        return SUCCESS;
    }

    public String formulaireInscription() {
        return INPUT;
    }

    public String inscription() {
        try {
            Client c = new Client();
            c.setNom(nom);
            c.setPrenom(prenom);
            c.setEmail(email);
            c.setTelephone(telephone);
            c.setNumeroPermis(numeroPermis);
            c.setDatePermis(date(datePermis, "date du permis"));
            c.setDateNaissance(date(dateNaissance, "date de naissance"));
            c.setAdresse(adresse);
            authMetier.inscrireClient(c, motDePasse);
            flash("Compte créé : vous pouvez vous connecter.");
            return SUCCESS;
        } catch (MetierException e) {
            return erreur(e, INPUT);
        }
    }

    private String accueilSelonRole() {
        String role = getRole();
        if (ROLE_ADMIN.equals(role)) {
            return "admin";
        }
        return ROLE_AGENT.equals(role) ? "agent" : "client";
    }

    static String roleDe(Utilisateur u) {
        if (u instanceof Administrateur) {
            return ROLE_ADMIN;
        }
        return u instanceof Agent ? ROLE_AGENT : ROLE_CLIENT;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getNumeroPermis() { return numeroPermis; }
    public void setNumeroPermis(String numeroPermis) { this.numeroPermis = numeroPermis; }
    public String getDatePermis() { return datePermis; }
    public void setDatePermis(String datePermis) { this.datePermis = datePermis; }
    public String getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(String dateNaissance) { this.dateNaissance = dateNaissance; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
}
