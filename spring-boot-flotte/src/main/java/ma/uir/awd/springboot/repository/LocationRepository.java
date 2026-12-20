package ma.uir.awd.springboot.repository;

import ma.uir.awd.model.Location;
import ma.uir.awd.model.StatutLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LocationRepository extends JpaRepository<Location, Long> {

    /** Le véhicule n'est pas encore rendu alors que son retour était prévu avant aujourd'hui. */
    @Query("SELECT COUNT(l) FROM Location l WHERE l.reservation.vehicule.id = :id "
            + "AND l.statut = :statut AND l.dateRetourPrevue < CURRENT_DATE")
    long compterLocationsEnRetard(@Param("id") Long idVehicule, @Param("statut") StatutLocation statut);
}
