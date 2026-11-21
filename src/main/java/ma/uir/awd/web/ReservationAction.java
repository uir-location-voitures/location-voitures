package ma.uir.awd.web;

import ma.uir.awd.metier.AdministrationMetierImpl;
import ma.uir.awd.metier.IAdministrationMetier;
import ma.uir.awd.metier.IReservationMetier;
import ma.uir.awd.metier.IVehiculeMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.ReservationMetierImpl;
import ma.uir.awd.metier.VehiculeMetierImpl;
import ma.uir.awd.model.Equipement;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.Vehicule;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Client : réserver, voir et annuler ses réservations.
 * Agent  : file d'attente, valider ou refuser (avec l'aide de l'IA).
 */
public class ReservationAction extends BaseAction {

    private final IReservationMetier reservationMetier = new ReservationMetierImpl();
    private final IVehiculeMetier vehiculeMetier = new VehiculeMetierImpl();
    private final IAdministrationMetier administrationMetier = new AdministrationMetierImpl();

    private Long id;               // réservation
    private Long vehiculeId;
    private String dateDebut;
    private String dateFin;
    private String kmEstime;
    private List<Long> equipementIds = new ArrayList<>();
    private String motif;

    private Vehicule vehicule;
    private BigDecimal prixEstime;
    private List<Equipement> equipements = Collections.emptyList();
    private List<Reservation> reservations = Collections.emptyList();

    // ================================================================ Client

    /** Formulaire de réservation d'un véhicule pour la période choisie. */
    public String formulaire() {
        try {
            chargerFormulaire();
            return INPUT;
        } catch (MetierException e) {
            flash("Erreur : " + e.getMessage());
            return "recherche";
        }
    }

    public String reserver() {
        try {
            Reservation r = reservationMetier.reserver(utilisateurId(), vehiculeId,
                    date(dateDebut, "date de début"), date(dateFin, "date de fin"),
                    entier(kmEstime, "kilométrage estimé"), equipementIds);
            flash("Réservation n° " + r.getId() + " envoyée : un agent va la valider.");
            return SUCCESS;
        } catch (MetierException e) {
            addActionError(e.getMessage());
            try {
                chargerFormulaire();
            } catch (MetierException ignore) {
                // le message principal est déjà affiché
            }
            return INPUT;
        }
    }

    public String mesReservations() {
        reservations = reservationMetier.mesReservations(utilisateurId());
        return SUCCESS;
    }

    public String annuler() {
        try {
            reservationMetier.annuler(id, utilisateurId());
            flash("Réservation n° " + id + " annulée.");
        } catch (MetierException e) {
            flash("Erreur : " + e.getMessage());
        }
        return SUCCESS;
    }

    private void chargerFormulaire() {
        vehicule = vehiculeMetier.trouver(vehiculeId);
        equipements = administrationMetier.equipementsActifs();
        prixEstime = reservationMetier.estimerPrix(vehiculeId, date(dateDebut, "date de début"),
                date(dateFin, "date de fin"), equipementIds);
    }

    // ================================================================ Agent

    public String fileAttente() {
        reservations = reservationMetier.reservationsEnAttente();
        return SUCCESS;
    }

    public String valider() {
        try {
            reservationMetier.valider(id, utilisateurId());
            flash("Réservation n° " + id + " validée.");
        } catch (MetierException e) {
            flash("Erreur : " + e.getMessage());
        }
        return SUCCESS;
    }

    public String refuser() {
        try {
            reservationMetier.refuser(id, utilisateurId(), motif);
            flash("Réservation n° " + id + " refusée.");
        } catch (MetierException e) {
            flash("Erreur : " + e.getMessage());
        }
        return SUCCESS;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getVehiculeId() { return vehiculeId; }
    public void setVehiculeId(Long vehiculeId) { this.vehiculeId = vehiculeId; }
    public String getDateDebut() { return dateDebut; }
    public void setDateDebut(String dateDebut) { this.dateDebut = dateDebut; }
    public String getDateFin() { return dateFin; }
    public void setDateFin(String dateFin) { this.dateFin = dateFin; }
    public String getKmEstime() { return kmEstime; }
    public void setKmEstime(String kmEstime) { this.kmEstime = kmEstime; }
    public List<Long> getEquipementIds() { return equipementIds; }
    public void setEquipementIds(List<Long> equipementIds) { this.equipementIds = equipementIds; }
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }
    public Vehicule getVehicule() { return vehicule; }
    public BigDecimal getPrixEstime() { return prixEstime; }
    public List<Equipement> getEquipements() { return equipements; }
    public List<Reservation> getReservations() { return reservations; }
}
