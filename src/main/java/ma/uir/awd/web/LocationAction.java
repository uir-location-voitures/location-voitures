package ma.uir.awd.web;

import ma.uir.awd.metier.FactureMetierImpl;
import ma.uir.awd.metier.IFactureMetier;
import ma.uir.awd.metier.ILocationMetier;
import ma.uir.awd.metier.LigneLocation;
import ma.uir.awd.metier.IReservationMetier;
import ma.uir.awd.metier.LocationMetierImpl;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.ReservationMetierImpl;
import ma.uir.awd.model.Facture;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Reservation;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/** Agent : départs (pick-up), locations en cours, retours et factures. */
public class LocationAction extends BaseAction {

    private static final String SESSION_FACTURE = "derniereFacture";

    private final ILocationMetier locationMetier = new LocationMetierImpl();
    private final IReservationMetier reservationMetier = new ReservationMetierImpl();
    private final IFactureMetier factureMetier = new FactureMetierImpl();

    private Long id;               // réservation (départ) ou location (retour)
    private String km;
    private String carburant;
    private String dateRetour;     // format HTML datetime-local : 2026-11-21T15:30

    private List<Reservation> reservations = Collections.emptyList();
    private List<Location> locations = Collections.emptyList();
    private Facture facture;
    private Long factureId;
    private List<LigneLocation> historique = Collections.emptyList();

    public String departs() {
        reservations = reservationMetier.reservationsConfirmees();
        return SUCCESS;
    }

    public String demarrer() {
        try {
            Location l = locationMetier.demarrer(id, utilisateurId(),
                    entier(km, "kilométrage"), entier(carburant, "carburant"));
            String risque = l.getRisqueRetard() == null ? "indisponible"
                    : Math.round(l.getRisqueRetard() * 100) + " %";
            flash("Départ enregistré (location n° " + l.getId() + "). Risque de retard : " + risque + ".");
        } catch (MetierException e) {
            flash("Erreur : " + e.getMessage());
        }
        return SUCCESS;
    }

    public String enCours() {
        locations = locationMetier.locationsEnCours();
        return SUCCESS;
    }

    public String retour() {
        try {
            LocalDateTime quand = vide(dateRetour) ? null : LocalDateTime.parse(dateRetour.trim());
            Facture f = locationMetier.enregistrerRetour(id, quand,
                    entier(km, "kilométrage"), entier(carburant, "carburant"));
            session().put(SESSION_FACTURE, f);
            flash("Retour enregistré : facture " + f.getNumero() + ".");
            return SUCCESS;
        } catch (java.time.format.DateTimeParseException e) {
            flash("Erreur : date de retour invalide.");
            return "liste";
        } catch (MetierException e) {
            flash("Erreur : " + e.getMessage());
            return "liste";
        }
    }

    /**
     * Affiche une facture : celle demandée (factureId, depuis l'historique)
     * ou, sinon, la dernière émise par cet agent (juste après un retour).
     */
    public String facture() {
        if (factureId != null) {
            try {
                facture = factureMetier.facture(factureId);
                return SUCCESS;
            } catch (MetierException e) {
                flash("Erreur : " + e.getMessage());
                return "liste";
            }
        }
        facture = (Facture) session().get(SESSION_FACTURE);
        return facture == null ? "liste" : SUCCESS;
    }

    /** Historique des locations gérées par l'agent connecté (départ ou retour). */
    public String historique() {
        historique = locationMetier.historiqueAgentAvecFactures(utilisateurId());
        return SUCCESS;
    }

    /** Chiffre d'affaires TTC des locations facturées de l'historique. */
    public java.math.BigDecimal getTotalHistorique() {
        return historique.stream()
                .filter(l -> l.getFacture() != null)
                .map(l -> l.getFacture().getMontantTtc())
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
    }

    public LocalDate getAujourdhui() {
        return LocalDate.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getKm() { return km; }
    public void setKm(String km) { this.km = km; }
    public String getCarburant() { return carburant; }
    public void setCarburant(String carburant) { this.carburant = carburant; }
    public String getDateRetour() { return dateRetour; }
    public void setDateRetour(String dateRetour) { this.dateRetour = dateRetour; }
    public List<Reservation> getReservations() { return reservations; }
    public List<Location> getLocations() { return locations; }
    public Facture getFacture() { return facture; }
    public Long getFactureId() { return factureId; }
    public void setFactureId(Long factureId) { this.factureId = factureId; }
    public List<LigneLocation> getHistorique() { return historique; }
}
