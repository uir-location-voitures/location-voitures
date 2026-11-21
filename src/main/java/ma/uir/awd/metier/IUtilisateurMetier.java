package ma.uir.awd.metier;

import ma.uir.awd.model.Utilisateur;

import java.util.List;

/** Gestion des comptes par l'administrateur. */
public interface IUtilisateurMetier {

    Utilisateur creer(Utilisateur utilisateur, String motDePasse);

    /** Modifie nom, prénom, email, téléphone et état actif (pas le mot de passe). */
    Utilisateur modifier(Utilisateur utilisateur);

    void changerMotDePasse(Long idUtilisateur, String nouveauMotDePasse);

    /**
     * Suppression logique : le compte est désactivé (actif = false).
     * Les réservations, locations et factures liées sont conservées.
     */
    void supprimer(Long idUtilisateur);

    Utilisateur trouver(Long idUtilisateur);

    List<Utilisateur> lister();
}
