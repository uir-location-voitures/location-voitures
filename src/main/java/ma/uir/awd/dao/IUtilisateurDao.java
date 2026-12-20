package ma.uir.awd.dao;

import ma.uir.awd.model.Utilisateur;

public interface IUtilisateurDao
        extends IGenericDao<Utilisateur, Long> {

    Utilisateur findByEmail(String email);

    /**
     * Nombre d'enregistrements qui font référence à ce compte :
     * réservations (client), réservations traitées et locations (agent),
     * modèles IA entraînés (administrateur). Suppression définitive refusée si > 0.
     */
    long compterHistorique(Long idUtilisateur);

    /** Nombre de comptes administrateur actifs (on garde toujours au moins un administrateur). */
    long compterAdministrateursActifs();
}
