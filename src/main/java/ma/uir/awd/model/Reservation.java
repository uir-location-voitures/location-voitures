package ma.uir.awd.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

/**
 * Réservation du diagramme 04.
 * - période semi-ouverte [dateDebut, dateFin[ ;
 * - many-to-many avec Equipement (table reservation_equipement) ;
 * - risqueNonHonoree : probabilité (IA) que la réservation ne soit pas honorée.
 * La location liée se lit par ILocationDao (côté propriétaire de la relation),
 * ce qui évite de charger une location à chaque réservation listée.
 */
@Entity
@Table(name = "reservation")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicule_id", nullable = false)
    private Vehicule vehicule;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @Column(name = "km_estime", nullable = false)
    private Integer kmEstime;

    @Column(name = "risque_non_honoree")
    private Double risqueNonHonoree;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutReservation statut;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private Agent agent;

    @Column(name = "date_traitement")
    private LocalDateTime dateTraitement;

    @Column(name = "motif_refus", length = 255)
    private String motifRefus;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "reservation_equipement",
            joinColumns = @JoinColumn(name = "reservation_id"),
            inverseJoinColumns = @JoinColumn(name = "equipement_id"))
    private Set<Equipement> equipements = new HashSet<>();

    public Reservation() {
    }

    /** Attribut dérivé /nbJours = dateFin − dateDebut. */
    public long getNbJours() {
        return ChronoUnit.DAYS.between(dateDebut, dateFin);
    }

    /** Validation par un agent : EN_ATTENTE -> CONFIRMEE. */
    public void valider(Agent agentQuiValide) {
        this.statut = StatutReservation.CONFIRMEE;
        this.agent = agentQuiValide;
        this.dateTraitement = LocalDateTime.now();
    }

    /** Refus par un agent : EN_ATTENTE -> REFUSEE. */
    public void refuser(Agent agentQuiRefuse, String motif) {
        this.statut = StatutReservation.REFUSEE;
        this.agent = agentQuiRefuse;
        this.motifRefus = motif;
        this.dateTraitement = LocalDateTime.now();
    }

    /** Annulation par le client : EN_ATTENTE ou CONFIRMEE -> ANNULEE. */
    public void annuler() {
        this.statut = StatutReservation.ANNULEE;
    }

    public void ajouterEquipement(Equipement e) {
        equipements.add(e);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Vehicule getVehicule() {
        return vehicule;
    }

    public void setVehicule(Vehicule vehicule) {
        this.vehicule = vehicule;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public Integer getKmEstime() {
        return kmEstime;
    }

    public void setKmEstime(Integer kmEstime) {
        this.kmEstime = kmEstime;
    }

    public Double getRisqueNonHonoree() {
        return risqueNonHonoree;
    }

    public void setRisqueNonHonoree(Double risqueNonHonoree) {
        this.risqueNonHonoree = risqueNonHonoree;
    }

    public StatutReservation getStatut() {
        return statut;
    }

    public void setStatut(StatutReservation statut) {
        this.statut = statut;
    }

    public Agent getAgent() {
        return agent;
    }

    public void setAgent(Agent agent) {
        this.agent = agent;
    }

    public LocalDateTime getDateTraitement() {
        return dateTraitement;
    }

    public void setDateTraitement(LocalDateTime dateTraitement) {
        this.dateTraitement = dateTraitement;
    }

    public String getMotifRefus() {
        return motifRefus;
    }

    public void setMotifRefus(String motifRefus) {
        this.motifRefus = motifRefus;
    }

    public Set<Equipement> getEquipements() {
        return equipements;
    }

    public void setEquipements(Set<Equipement> equipements) {
        this.equipements = equipements;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Reservation)) {
            return false;
        }
        Reservation autre = (Reservation) o;
        return id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Reservation{id=" + id + ", " + dateDebut + " -> " + dateFin + ", " + statut + "}";
    }
}
