package ma.uir.awd.model;

import java.time.LocalDateTime;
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
import javax.persistence.Table;

/** Historique des modèles IA entraînés (FIABILITE ou RETARD) et de leurs métriques. */
@Entity
@Table(name = "modele_prediction")
public class ModelePrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "administrateur_id", nullable = false)
    private Administrateur administrateur;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_modele", nullable = false)
    private TypeModele typeModele;

    @Column(name = "algorithme", nullable = false, length = 50)
    private String algorithme;

    @Column(name = "date_entrainement", nullable = false)
    private LocalDateTime dateEntrainement;

    @Column(name = "chemin_fichier", nullable = false, length = 255)
    private String cheminFichier;

    @Column(name = "taille_train", nullable = false)
    private Integer tailleTrain;

    @Column(name = "taille_test", nullable = false)
    private Integer tailleTest;

    @Column(name = "f1", nullable = false)
    private Double f1;

    @Column(name = "precision_score", nullable = false)
    private Double precision;

    @Column(name = "rappel", nullable = false)
    private Double rappel;

    @Column(name = "f1_baseline", nullable = false)
    private Double f1Baseline;

    @Column(name = "actif", nullable = false)
    private Boolean actif;

    public ModelePrediction() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Administrateur getAdministrateur() {
        return administrateur;
    }

    public void setAdministrateur(Administrateur administrateur) {
        this.administrateur = administrateur;
    }

    public TypeModele getTypeModele() {
        return typeModele;
    }

    public void setTypeModele(TypeModele typeModele) {
        this.typeModele = typeModele;
    }

    public String getAlgorithme() {
        return algorithme;
    }

    public void setAlgorithme(String algorithme) {
        this.algorithme = algorithme;
    }

    public LocalDateTime getDateEntrainement() {
        return dateEntrainement;
    }

    public void setDateEntrainement(LocalDateTime dateEntrainement) {
        this.dateEntrainement = dateEntrainement;
    }

    public String getCheminFichier() {
        return cheminFichier;
    }

    public void setCheminFichier(String cheminFichier) {
        this.cheminFichier = cheminFichier;
    }

    public Integer getTailleTrain() {
        return tailleTrain;
    }

    public void setTailleTrain(Integer tailleTrain) {
        this.tailleTrain = tailleTrain;
    }

    public Integer getTailleTest() {
        return tailleTest;
    }

    public void setTailleTest(Integer tailleTest) {
        this.tailleTest = tailleTest;
    }

    public Double getF1() {
        return f1;
    }

    public void setF1(Double f1) {
        this.f1 = f1;
    }

    public Double getPrecision() {
        return precision;
    }

    public void setPrecision(Double precision) {
        this.precision = precision;
    }

    public Double getRappel() {
        return rappel;
    }

    public void setRappel(Double rappel) {
        this.rappel = rappel;
    }

    public Double getF1Baseline() {
        return f1Baseline;
    }

    public void setF1Baseline(Double f1Baseline) {
        this.f1Baseline = f1Baseline;
    }

    public Boolean getActif() {
        return actif;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ModelePrediction)) {
            return false;
        }
        ModelePrediction autre = (ModelePrediction) o;
        return id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "ModelePrediction{id=" + id + ", " + typeModele + ", f1=" + f1 + ", actif=" + actif + "}";
    }
}
