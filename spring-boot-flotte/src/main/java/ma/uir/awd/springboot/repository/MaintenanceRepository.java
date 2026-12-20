package ma.uir.awd.springboot.repository;

import ma.uir.awd.model.Maintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MaintenanceRepository extends JpaRepository<Maintenance, Long> {

    /** Requête dérivée du nom de la méthode (Spring Data). */
    List<Maintenance> findByVehiculeIdOrderByDateDebutDesc(Long idVehicule);

    @Query("SELECT COUNT(m) FROM Maintenance m WHERE m.vehicule.id = :id "
            + "AND m.dateDebut < :fin AND (m.dateFin IS NULL OR m.dateFin > :debut)")
    long compterChevauchements(@Param("id") Long idVehicule,
                                @Param("debut") LocalDate debut,
                                @Param("fin") LocalDate fin);
}
