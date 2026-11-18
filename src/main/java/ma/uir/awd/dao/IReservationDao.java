
package ma.uir.awd.dao;

import ma.uir.awd.model.Reservation;

import java.time.LocalDate;
import java.util.List;

public interface IReservationDao
        extends IGenericDao<Reservation, Long> {

    List<Reservation> findByClient(Long idClient);

    Reservation findByIdPourMiseAJour(Long id);

    boolean existeConflit(
            Long idVehicule,
            LocalDate debut,
            LocalDate fin
    );

    Integer compterEnCoursParClient(Long idClient);

    List<Reservation> findEnAttente();

    List<Reservation> findCloturees();
}
