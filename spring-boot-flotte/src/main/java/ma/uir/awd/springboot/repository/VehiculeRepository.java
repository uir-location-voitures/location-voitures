package ma.uir.awd.springboot.repository;

import ma.uir.awd.model.TypeBoite;
import ma.uir.awd.model.TypeCarburant;
import ma.uir.awd.model.Vehicule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/** Remplace VehiculeDaoImpl : Spring Data JPA génère l'implémentation. */
public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {

    /** Recherche multicritère (un critère null est ignoré), catégorie chargée. */
    @Query("SELECT v FROM Vehicule v JOIN FETCH v.categorie c "
            + "WHERE (:categorieId IS NULL OR c.id = :categorieId) "
            + "AND (:carburant IS NULL OR v.carburant = :carburant) "
            + "AND (:boite IS NULL OR v.boiteVitesse = :boite) "
            + "AND (:prixMin IS NULL OR v.tarifJournalier >= :prixMin) "
            + "AND (:prixMax IS NULL OR v.tarifJournalier <= :prixMax) "
            + "ORDER BY c.id, v.tarifJournalier")
    List<Vehicule> rechercher(@Param("categorieId") Long categorieId,
                             @Param("carburant") TypeCarburant carburant,
                             @Param("boite") TypeBoite boite,
                             @Param("prixMin") BigDecimal prixMin,
                             @Param("prixMax") BigDecimal prixMax);

    /** Verrou en écriture (SELECT ... FOR UPDATE), comme findByIdPourMiseAJour. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Vehicule v WHERE v.id = :id")
    Optional<Vehicule> trouverPourMiseAJour(@Param("id") Long id);
}
