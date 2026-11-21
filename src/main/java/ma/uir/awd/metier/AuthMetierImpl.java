package ma.uir.awd.metier;

import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.dao.UtilisateurDaoImpl;
import ma.uir.awd.model.Client;
import ma.uir.awd.model.Utilisateur;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

public class AuthMetierImpl implements IAuthMetier {

    static final int AGE_MINIMUM = 18;
    static final int ANCIENNETE_PERMIS_MINIMUM = 1;
    static final int LONGUEUR_MOT_DE_PASSE_MINIMUM = 6;

    private final IUtilisateurDao utilisateurDao;

    public AuthMetierImpl() {
        this(new UtilisateurDaoImpl());
    }

    public AuthMetierImpl(IUtilisateurDao utilisateurDao) {
        this.utilisateurDao = utilisateurDao;
    }

    @Override
    public Client inscrireClient(Client client, String motDePasse) {
        verifierClient(client);
        verifierMotDePasse(motDePasse);

        String email = client.getEmail().trim().toLowerCase();
        if (utilisateurDao.findByEmail(email) != null) {
            throw new MetierException("Un compte existe déjà avec cet email.");
        }

        client.setEmail(email);
        client.setNom(client.getNom().trim());
        client.setPrenom(client.getPrenom().trim());
        client.setNumeroPermis(client.getNumeroPermis().trim().toUpperCase());
        client.definirMotDePasse(motDePasse);
        client.setActif(Boolean.TRUE);
        client.setDateCreation(LocalDateTime.now());

        return TransactionMetier.executer(() -> (Client) utilisateurDao.save(client));
    }

    @Override
    public Utilisateur authentifier(String email, String motDePasse) {
        if (estVide(email) || estVide(motDePasse)) {
            throw new MetierException("Veuillez saisir votre email et votre mot de passe.");
        }
        Utilisateur u = utilisateurDao.findByEmail(email.trim());
        // Même message dans tous les cas : on ne révèle pas si l'email existe
        if (u == null || !u.verifierMotDePasse(motDePasse)) {
            throw new MetierException("Email ou mot de passe incorrect.");
        }
        if (!Boolean.TRUE.equals(u.getActif())) {
            throw new MetierException("Ce compte est désactivé. Contactez l'agence.");
        }
        return u;
    }

    private void verifierClient(Client c) {
        if (c == null) {
            throw new MetierException("Informations du client manquantes.");
        }
        if (estVide(c.getNom()) || estVide(c.getPrenom())) {
            throw new MetierException("Le nom et le prénom sont obligatoires.");
        }
        if (estVide(c.getEmail()) || !c.getEmail().trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new MetierException("Adresse email invalide.");
        }
        if (estVide(c.getNumeroPermis())) {
            throw new MetierException("Le numéro de permis est obligatoire.");
        }
        if (c.getDateNaissance() == null || c.getDatePermis() == null) {
            throw new MetierException("La date de naissance et la date du permis sont obligatoires.");
        }
        LocalDate aujourdhui = LocalDate.now();
        if (Period.between(c.getDateNaissance(), aujourdhui).getYears() < AGE_MINIMUM) {
            throw new MetierException("Il faut avoir au moins " + AGE_MINIMUM + " ans pour louer un véhicule.");
        }
        if (c.getDatePermis().isAfter(aujourdhui)
                || Period.between(c.getDatePermis(), aujourdhui).getYears() < ANCIENNETE_PERMIS_MINIMUM) {
            throw new MetierException("Le permis doit avoir au moins " + ANCIENNETE_PERMIS_MINIMUM + " an.");
        }
    }

    private void verifierMotDePasse(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < LONGUEUR_MOT_DE_PASSE_MINIMUM) {
            throw new MetierException("Le mot de passe doit contenir au moins "
                    + LONGUEUR_MOT_DE_PASSE_MINIMUM + " caractères.");
        }
    }

    private static boolean estVide(String s) {
        return s == null || s.isBlank();
    }
}
