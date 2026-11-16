package ma.uir.awd.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;

/**
 * Location (contrat) du diagramme 04.
 * « En retard » n'est pas stocké : il est calculé par estEnRetard().
 * Attributs dérivés : /joursRetard, /kmParcourus, /ecartKm.
 */
@Entity
@Table(name = "location")
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false, unique = true)
    private Reservation reservation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(name = "date_depart", nullable = false)
    private LocalDateTime dateDepart;

    @Column(name = "km_depart", nullable = false)
    private Integer kmDepart;

    @Column(name = "carburant_depart", nullable = false)
    private Integer carburantDepart;

    @Column(name = "date_retour_prevue", nullable = false)
    private LocalDate dateRetourPrevue;

    @Column(name = "date_retour_effective")
    private LocalDateTime dateRetourEffective;

    @Column(name = "km_retour")
    private Integer kmRetour;

    @Column(name = "carburant_retour")
    private Integer carburantRetour;

    @Column(name = "risque_retard")
    private Double risqueRetard;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutLocation statut;

    public Location() {
    }

    /** En cours et date de retour prévue dépassée (signal rouge). */
    public boolean estEnRetard() {
        if (statut == StatutLocation.EN_COURS) {
            return LocalDate.now().isAfter(dateRetourPrevue);
        }
        return getJoursRetard() > 0;
    }

    /** Attribut dérivé /joursRetard. */
    public long getJoursRetard() {
        LocalDate fin = dateRetourEffective != null ? dateRetourEffective.toLocalDate() : LocalDate.now();
        return Math.max(0, ChronoUnit.DAYS.between(dateRetourPrevue, fin));
    }

    /** Attribut dérivé /kmParcourus = kmRetour − kmDepart (null tant que non rendue). */
    public Integer getKmParcourus() {
        return kmRetour == null ? null : kmRetour - kmDepart;
    }

    /** Attribut dérivé /ecartKm = kmParcourus − kmEstime de la réservation. */
    public Integer getEcartKm() {
        Integer parcourus = getKmParcourus();
        return parcourus == null ? null : parcourus - reservation.getKmEstime();
    }

    /** Clôture au retour du véhicule : EN_COURS -> TERMINEE. */
    public void cloturer(LocalDateTime dateRetour, int km, int carburant) {
        this.dateRetourEffective = dateRetour;
        this.kmRetour = km;
        this.carburantRetour = carburant;
        this.statut = StatutLocation.TERMINEE;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
    }

    public Agent getAgent() {
        return agent;
    }

    public void setAgent(Agent agent) {
        this.agent = agent;
    }

    public LocalDateTime getDateDepart() {
        return dateDepart;
    }

    public void setDateDepart(LocalDateTime dateDepart) {
        this.dateDepart = dateDepart;
    }

    public Integer getKmDepart() {
        return kmDepart;
    }

    public void setKmDepart(Integer kmDepart) {
        this.kmDepart = kmDepart;
    }

    public Integer getCarburantDepart() {
        return carburantDepart;
    }

    public void setCarburantDepart(Integer carburantDepart) {
        this.carburantDepart = carburantDepart;
    }

    public LocalDate getDateRetourPrevue() {
        return dateRetourPrevue;
    }

    public void setDateRetourPrevue(LocalDate dateRetourPrevue) {
        this.dateRetourPrevue = dateRetourPrevue;
    }

    public LocalDateTime getDateRetourEffective() {
        return dateRetourEffective;
    }

    public void setDateRetourEffective(LocalDateTime dateRetourEffective) {
        this.dateRetourEffective = dateRetourEffective;
    }

    public Integer getKmRetour() {
        return kmRetour;
    }

    public void setKmRetour(Integer kmRetour) {
        this.kmRetour = kmRetour;
    }

    public Integer getCarburantRetour() {
        return carburantRetour;
    }

    public void setCarburantRetour(Integer carburantRetour) {
        this.carburantRetour = carburantRetour;
    }

    public Double getRisqueRetard() {
        return risqueRetard;
    }

    public void setRisqueRetard(Double risqueRetard) {
        this.risqueRetard = risqueRetard;
    }

    public StatutLocation getStatut() {
        return statut;
    }

    public void setStatut(StatutLocation statut) {
        this.statut = statut;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Location)) {
            return false;
        }
        Location autre = (Location) o;
        return id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Location{id=" + id + ", depart=" + dateDepart + ", prevue=" + dateRetourPrevue + ", " + statut + "}";
    }
}
