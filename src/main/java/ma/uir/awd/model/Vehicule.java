package ma.uir.awd.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.CascadeType;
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
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.Table;

/**
 * Véhicule du diagramme 04.
 * Composition Vehicule ◆ Maintenance : cascade + orphanRemoval.
 * La disponibilité sur une période est vérifiée par la couche métier
 * (IReservationMetier.estDisponible), pas par l'entité.
 */
@Entity
@Table(name = "vehicule")
public class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categorie_id", nullable = false)
    private Categorie categorie;

    @Column(name = "marque", nullable = false, length = 50)
    private String marque;

    @Column(name = "modele", nullable = false, length = 50)
    private String modele;

    @Column(name = "immatriculation", nullable = false, unique = true, length = 20)
    private String immatriculation;

    @Enumerated(EnumType.STRING)
    @Column(name = "carburant", nullable = false)
    private TypeCarburant carburant;

    @Enumerated(EnumType.STRING)
    @Column(name = "boite_vitesse", nullable = false)
    private TypeBoite boiteVitesse;

    @Column(name = "nb_places", nullable = false)
    private Integer nbPlaces;

    @Column(name = "tarif_journalier", nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifJournalier;

    @Column(name = "kilometrage", nullable = false)
    private Integer kilometrage;

    @Column(name = "photo", length = 255)
    private String photo;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutVehicule statut;

    @OneToMany(mappedBy = "vehicule", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateDebut DESC")
    private List<Maintenance> maintenances = new ArrayList<>();

    public Vehicule() {
    }

    /** Ajoute une maintenance à l'historique (garde les deux côtés cohérents). */
    public void ajouterMaintenance(Maintenance m) {
        maintenances.add(m);
        m.setVehicule(this);
    }

    public String getLibelle() {
        return marque + " " + modele + " (" + immatriculation + ")";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    public String getMarque() {
        return marque;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public String getModele() {
        return modele;
    }

    public void setModele(String modele) {
        this.modele = modele;
    }

    public String getImmatriculation() {
        return immatriculation;
    }

    public void setImmatriculation(String immatriculation) {
        this.immatriculation = immatriculation;
    }

    public TypeCarburant getCarburant() {
        return carburant;
    }

    public void setCarburant(TypeCarburant carburant) {
        this.carburant = carburant;
    }

    public TypeBoite getBoiteVitesse() {
        return boiteVitesse;
    }

    public void setBoiteVitesse(TypeBoite boiteVitesse) {
        this.boiteVitesse = boiteVitesse;
    }

    public Integer getNbPlaces() {
        return nbPlaces;
    }

    public void setNbPlaces(Integer nbPlaces) {
        this.nbPlaces = nbPlaces;
    }

    public BigDecimal getTarifJournalier() {
        return tarifJournalier;
    }

    public void setTarifJournalier(BigDecimal tarifJournalier) {
        this.tarifJournalier = tarifJournalier;
    }

    public Integer getKilometrage() {
        return kilometrage;
    }

    public void setKilometrage(Integer kilometrage) {
        this.kilometrage = kilometrage;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public StatutVehicule getStatut() {
        return statut;
    }

    public void setStatut(StatutVehicule statut) {
        this.statut = statut;
    }

    public List<Maintenance> getMaintenances() {
        return maintenances;
    }

    public void setMaintenances(List<Maintenance> maintenances) {
        this.maintenances = maintenances;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Vehicule)) {
            return false;
        }
        Vehicule autre = (Vehicule) o;
        return id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Vehicule{id=" + id + ", " + marque + " " + modele + ", " + immatriculation + ", " + statut + "}";
    }
}
