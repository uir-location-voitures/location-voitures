package ma.uir.awd.metier;

import ma.uir.awd.model.Reservation;

import java.time.LocalDate;
import java.util.List;

public interface IReservationMetier {

    /**
     * Le client réserve un véhicule. La réservation est créée EN_ATTENTE :
     * un agent doit la valider. Le risque de non-présentation (IA) est
     * calculé si un modèle est actif.
     */
    Reservation reserver(Long idClient, Long idVehicule, LocalDate debut, LocalDate fin,
                         Integer kmEstime, List<Long> idsEquipements);

    /** Montant estimé (hors pénalités, TTC) affiché avant de confirmer la réservation. */
    java.math.BigDecimal estimerPrix(Long idVehicule, LocalDate debut, LocalDate fin, List<Long> idsEquipements);

    /** File d'attente de l'agent, de la plus ancienne à la plus récente. */
    List<Reservation> reservationsEnAttente();

    /** L'agent valide : EN_ATTENTE -> CONFIRMEE. */
    void valider(Long idReservation, Long idAgent);

    /** L'agent refuse avec un motif : EN_ATTENTE -> REFUSEE. */
    void refuser(Long idReservation, Long idAgent, String motif);

    /** Le client annule sa réservation : EN_ATTENTE ou CONFIRMEE -> ANNULEE. */
    void annuler(Long idReservation, Long idClient);

    List<Reservation> mesReservations(Long idClient);

    /** Réservations confirmées : départs à préparer par l'agent. */
    List<Reservation> reservationsConfirmees();
}
