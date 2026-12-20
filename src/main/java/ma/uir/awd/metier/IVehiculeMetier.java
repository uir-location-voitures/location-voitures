package ma.uir.awd.metier;

import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.Maintenance;
import ma.uir.awd.model.Vehicule;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

/** Gestion de la flotte (agent) et recherche de véhicules (client). */
public interface IVehiculeMetier {

    Vehicule ajouter(Vehicule vehicule);

    /** Modifie les caractéristiques (pas le statut ni le kilométrage). */
    Vehicule modifier(Vehicule vehicule);

    /** Refusé si le véhicule a déjà été réservé (historique à conserver). */
    void supprimer(Long idVehicule);

    /**
     * Suppression sécurisée : en plus des règles de supprimer(id), l'agent doit
     * retaper l'immatriculation du véhicule pour confirmer.
     */
    void supprimer(Long idVehicule, String immatriculationConfirmee);

    /**
     * Raison pour laquelle le véhicule ne peut pas être supprimé,
     * ou null s'il peut l'être (affichée sur la page de confirmation).
     */
    String motifRefusSuppression(Long idVehicule);

    /** Nombre de réservations (historique) du véhicule. */
    long nombreReservations(Long idVehicule);

    /**
     * Enregistre la photo du véhicule (JPG, PNG ou WEBP, 2 Mo maximum)
     * et remplace l'ancienne.
     */
    Vehicule enregistrerPhoto(Long idVehicule, File fichier);

    /** Fichier de la photo du véhicule, ou null s'il n'en a pas. */
    File fichierPhoto(Long idVehicule);

    Vehicule trouver(Long idVehicule);

    /**
     * Recherche par critères. Si une période est donnée, ne garde que
     * les véhicules disponibles sur toute la période [début, fin[.
     */
    List<Vehicule> rechercher(CritereRecherche criteres);

    /** Vrai si aucune réservation, maintenance ni location en retard ne bloque la période. */
    boolean estDisponible(Long idVehicule, LocalDate debut, LocalDate fin);

    Maintenance mettreEnMaintenance(Long idVehicule, Maintenance maintenance);

    void terminerMaintenance(Long idMaintenance);

    List<Maintenance> historiqueMaintenance(Long idVehicule);
}
