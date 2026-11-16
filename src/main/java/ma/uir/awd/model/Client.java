package ma.uir.awd.model;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;

/**
 * Client du diagramme 04 (hérite d'Utilisateur, table client).
 * /age est un attribut dérivé : calculé, non stocké.
 */
@Entity
@Table(name = "client")
@PrimaryKeyJoinColumn(name = "id")
public class Client extends Utilisateur {

    @Column(name = "numero_permis", nullable = false, unique = true, length = 30)
    private String numeroPermis;

    @Column(name = "date_permis", nullable = false)
    private LocalDate datePermis;

    @Column(name = "date_naissance", nullable = false)
    private LocalDate dateNaissance;

    @Column(name = "adresse", length = 255)
    private String adresse;

    @OneToMany(mappedBy = "client")
    @OrderBy("dateDebut DESC")
    private List<Reservation> reservations = new ArrayList<>();

    public Client() {
    }

    /** Attribut dérivé /age = dateCourante − dateNaissance. */
    public int getAge() {
        return Period.between(dateNaissance, LocalDate.now()).getYears();
    }

    public String getNumeroPermis() {
        return numeroPermis;
    }

    public void setNumeroPermis(String numeroPermis) {
        this.numeroPermis = numeroPermis;
    }

    public LocalDate getDatePermis() {
        return datePermis;
    }

    public void setDatePermis(LocalDate datePermis) {
        this.datePermis = datePermis;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public void setReservations(List<Reservation> reservations) {
        this.reservations = reservations;
    }
}
