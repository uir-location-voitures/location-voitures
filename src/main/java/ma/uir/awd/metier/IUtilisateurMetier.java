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

    /**
     * Suppression définitive (DELETE) d'un compte sans historique.
     * Refusée : pour son propre compte, pour le dernier administrateur actif,
     * et si le compte a des réservations, locations ou modèles IA (il faut alors le désactiver).
     */
    void supprimerDefinitivement(Long idUtilisateur, Long idDemandeur);

    /** Nombre d'enregistrements liés au compte (0 = suppression définitive possible). */
    long historique(Long idUtilisateur);

    List<Utilisateur> lister();
}
