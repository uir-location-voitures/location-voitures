package ma.uir.awd.metier;

import ma.uir.awd.model.Facture;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.StatutLocation;

import java.time.LocalDateTime;
import java.util.List;

public interface ILocationMetier {

    /**
     * Départ du véhicule (pick-up) : la réservation CONFIRMEE devient CONVERTIE,
     * une location EN_COURS est créée, le véhicule passe LOUE.
     * Le risque de retard (IA) est calculé si un modèle est actif.
     */
    Location demarrer(Long idReservation, Long idAgent, Integer kmDepart, Integer carburantDepart);

    /**
     * Retour du véhicule : la location passe TERMINEE, le véhicule redevient
     * DISPONIBLE et la facture (avec pénalités de retard) est enregistrée.
     */
    Facture enregistrerRetour(Long idLocation, LocalDateTime dateRetour, Integer kmRetour, Integer carburantRetour);

    List<Location> locationsEnCours();

    List<Location> historiqueAgent(Long idAgent);

    /** Locations gérées par l'agent, avec leur facture (agent : « Mon historique »). */
    List<LigneLocation> historiqueAgentAvecFactures(Long idAgent);

    /**
     * Toutes les locations de l'agence avec leur facture (administrateur),
     * plus récentes d'abord. statut null = tous les statuts.
     */
    List<LigneLocation> toutesLesLocations(StatutLocation statut, int max);
}
