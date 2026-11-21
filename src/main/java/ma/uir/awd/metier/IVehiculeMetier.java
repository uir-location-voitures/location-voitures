package ma.uir.awd.metier;

import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.Maintenance;
import ma.uir.awd.model.Vehicule;

import java.time.LocalDate;
import java.util.List;

/** Gestion de la flotte (agent) et recherche de véhicules (client). */
public interface IVehiculeMetier {

    Vehicule ajouter(Vehicule vehicule);

    /** Modifie les caractéristiques (pas le statut ni le kilométrage). */
    Vehicule modifier(Vehicule vehicule);

    /** Refusé si le véhicule a déjà été réservé (historique à conserver). */
    void supprimer(Long idVehicule);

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
