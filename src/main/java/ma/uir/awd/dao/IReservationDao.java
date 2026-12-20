
package ma.uir.awd.dao;

import ma.uir.awd.model.Reservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface IReservationDao
        extends IGenericDao<Reservation, Long> {

    List<Reservation> findByClient(Long idClient);

    Reservation findByIdPourMiseAJour(Long id);

    boolean existeConflit(
            Long idVehicule,
            LocalDate debut,
            LocalDate fin
    );
    /** Nombre d'équipements par réservation (id -> nombre), pour les modèles IA. */
    Map<Long, Integer> compterEquipementsParReservation();
    Integer compterEnCoursParClient(Long idClient);

    List<Reservation> findEnAttente();

    List<Reservation> findCloturees();

    /** Réservations CONFIRMEE (départs à préparer par l'agent), client et véhicule chargés. */
    List<Reservation> findConfirmees();

    /** Nombre de réservations (tous statuts) d'un véhicule : son historique. */
    long compterParVehicule(Long idVehicule);
}
