package ma.uir.awd.model;

import java.math.BigDecimal;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/** Paramètres globaux de l'agence (une seule ligne, modifiée par l'administrateur). */
@Entity
@Table(name = "parametres")
public class Parametres {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "taux_tva", nullable = false, precision = 5, scale = 4)
    private BigDecimal tauxTva;

    @Column(name = "taux_penalite_retard", nullable = false, precision = 5, scale = 4)
    private BigDecimal tauxPenaliteRetard;

    @Column(name = "delai_grace", nullable = false)
    private Integer delaiGrace;

    @Column(name = "max_reservations_en_cours", nullable = false)
    private Integer maxReservationsEnCours;

    public Parametres() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getTauxTva() {
        return tauxTva;
    }

    public void setTauxTva(BigDecimal tauxTva) {
        this.tauxTva = tauxTva;
    }

    public BigDecimal getTauxPenaliteRetard() {
        return tauxPenaliteRetard;
    }

    public void setTauxPenaliteRetard(BigDecimal tauxPenaliteRetard) {
        this.tauxPenaliteRetard = tauxPenaliteRetard;
    }

    public Integer getDelaiGrace() {
        return delaiGrace;
    }

    public void setDelaiGrace(Integer delaiGrace) {
        this.delaiGrace = delaiGrace;
    }

    public Integer getMaxReservationsEnCours() {
        return maxReservationsEnCours;
    }

    public void setMaxReservationsEnCours(Integer maxReservationsEnCours) {
        this.maxReservationsEnCours = maxReservationsEnCours;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Parametres)) {
            return false;
        }
        Parametres autre = (Parametres) o;
        return id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Parametres{tva=" + tauxTva + ", penalite=" + tauxPenaliteRetard + ", grace=" + delaiGrace + ", max=" + maxReservationsEnCours + "}";
    }
}
