package ma.uir.awd.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;

/**
 * Facture : document figé. Les montants HT, TVA et TTC sont stockés
 * (et le taux de TVA recopié) pour qu'un changement de paramètres
 * ne modifie pas une facture déjà émise.
 */
@Entity
@Table(name = "facture")
public class Facture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id", nullable = false, unique = true)
    private Location location;

    @Column(name = "numero", nullable = false, unique = true, length = 30)
    private String numero;

    @Column(name = "date_emission", nullable = false)
    private LocalDateTime dateEmission;

    @Column(name = "nb_jours", nullable = false)
    private Integer nbJours;

    @Column(name = "montant_location", nullable = false, precision = 12, scale = 2)
    private BigDecimal montantLocation;

    @Column(name = "montant_equipements", nullable = false, precision = 12, scale = 2)
    private BigDecimal montantEquipements;

    @Column(name = "jours_retard", nullable = false)
    private Integer joursRetard;

    @Column(name = "penalites_retard", nullable = false, precision = 12, scale = 2)
    private BigDecimal penalitesRetard;

    @Column(name = "taux_tva", nullable = false, precision = 5, scale = 4)
    private BigDecimal tauxTva;

    @Column(name = "montant_ht", nullable = false, precision = 12, scale = 2)
    private BigDecimal montantHt;

    @Column(name = "montant_tva", nullable = false, precision = 12, scale = 2)
    private BigDecimal montantTva;

    @Column(name = "montant_ttc", nullable = false, precision = 12, scale = 2)
    private BigDecimal montantTtc;

    public Facture() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public LocalDateTime getDateEmission() {
        return dateEmission;
    }

    public void setDateEmission(LocalDateTime dateEmission) {
        this.dateEmission = dateEmission;
    }

    public Integer getNbJours() {
        return nbJours;
    }

    public void setNbJours(Integer nbJours) {
        this.nbJours = nbJours;
    }

    public BigDecimal getMontantLocation() {
        return montantLocation;
    }

    public void setMontantLocation(BigDecimal montantLocation) {
        this.montantLocation = montantLocation;
    }

    public BigDecimal getMontantEquipements() {
        return montantEquipements;
    }

    public void setMontantEquipements(BigDecimal montantEquipements) {
        this.montantEquipements = montantEquipements;
    }

    public Integer getJoursRetard() {
        return joursRetard;
    }

    public void setJoursRetard(Integer joursRetard) {
        this.joursRetard = joursRetard;
    }

    public BigDecimal getPenalitesRetard() {
        return penalitesRetard;
    }

    public void setPenalitesRetard(BigDecimal penalitesRetard) {
        this.penalitesRetard = penalitesRetard;
    }

    public BigDecimal getTauxTva() {
        return tauxTva;
    }

    public void setTauxTva(BigDecimal tauxTva) {
        this.tauxTva = tauxTva;
    }

    public BigDecimal getMontantHt() {
        return montantHt;
    }

    public void setMontantHt(BigDecimal montantHt) {
        this.montantHt = montantHt;
    }

    public BigDecimal getMontantTva() {
        return montantTva;
    }

    public void setMontantTva(BigDecimal montantTva) {
        this.montantTva = montantTva;
    }

    public BigDecimal getMontantTtc() {
        return montantTtc;
    }

    public void setMontantTtc(BigDecimal montantTtc) {
        this.montantTtc = montantTtc;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Facture)) {
            return false;
        }
        Facture autre = (Facture) o;
        return id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Facture{id=" + id + ", numero='" + numero + "', ttc=" + montantTtc + "}";
    }
}
