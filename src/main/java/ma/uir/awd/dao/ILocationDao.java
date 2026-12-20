
package ma.uir.awd.dao;

import ma.uir.awd.model.Location;
import ma.uir.awd.model.StatutLocation;

import java.util.List;

public interface ILocationDao
        extends IGenericDao<Location, Long> {

    List<Location> findByAgent(Long idAgent);

    List<Location> findEnCours();

    Boolean existeLocationEnRetard(Long idVehicule);

    List<Location> findTerminees();
    /** Locations terminées avec réservation, client, véhicule et catégorie chargés (entraînement IA). */
    List<Location> findTermineesPourEntrainement();

    /** Locations terminées d'un client (historique pour la prédiction de retard). */
    List<Location> findTermineesByClient(Long idClient);

    /** Locations gérées par un agent (plus récentes d'abord), client, véhicule et réservation chargés. */
    List<Location> findHistoriqueAgent(Long idAgent);

    /**
     * Toutes les locations (administrateur), plus récentes d'abord.
     * @param statut filtre facultatif (null = tous les statuts)
     * @param max    nombre maximal de lignes
     */
    List<Location> findToutes(StatutLocation statut, int max);
}
