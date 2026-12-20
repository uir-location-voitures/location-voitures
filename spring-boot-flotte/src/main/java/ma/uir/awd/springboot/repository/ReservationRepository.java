package ma.uir.awd.springboot.repository;

import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.StatutReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /** Même règle que ReservationDaoImpl.existeConflit (statuts EN_ATTENTE, CONFIRMEE, CONVERTIE). */
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.vehicule.id = :id "
            + "AND r.statut IN (:statuts) AND r.dateDebut < :fin AND r.dateFin > :debut")
    long compterConflits(@Param("id") Long idVehicule,
                          @Param("statuts") Collection<StatutReservation> statuts,
                          @Param("debut") LocalDate debut,
                          @Param("fin") LocalDate fin);

    /** Requête dérivée : nombre de réservations du véhicule (historique). */
    long countByVehiculeId(Long idVehicule);
}
