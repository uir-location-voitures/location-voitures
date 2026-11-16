package ma.uir.awd.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Critères de recherche de véhicules (formulaire de recherche).
 * Ce n'est pas une entité : aucun champ n'est obligatoire,
 * un critère null n'est pas appliqué.
 */
public class CritereRecherche {

    private Long categorieId;
    private TypeCarburant carburant;
    private TypeBoite boite;
    private BigDecimal prixMin;
    private BigDecimal prixMax;
    private LocalDate dateDebut;
    private LocalDate dateFin;

    public CritereRecherche() {
    }

    public Long getCategorieId() {
        return categorieId;
    }

    public void setCategorieId(Long categorieId) {
        this.categorieId = categorieId;
    }

    public TypeCarburant getCarburant() {
        return carburant;
    }

    public void setCarburant(TypeCarburant carburant) {
        this.carburant = carburant;
    }

    public TypeBoite getBoite() {
        return boite;
    }

    public void setBoite(TypeBoite boite) {
        this.boite = boite;
    }

    public BigDecimal getPrixMin() {
        return prixMin;
    }

    public void setPrixMin(BigDecimal prixMin) {
        this.prixMin = prixMin;
    }

    public BigDecimal getPrixMax() {
        return prixMax;
    }

    public void setPrixMax(BigDecimal prixMax) {
        this.prixMax = prixMax;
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

    /** Vrai si une période complète est demandée (filtre de disponibilité). */
    public boolean aUnePeriode() {
        return dateDebut != null && dateFin != null;
    }
}
