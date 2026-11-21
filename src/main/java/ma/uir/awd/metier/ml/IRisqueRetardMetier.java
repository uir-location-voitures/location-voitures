package ma.uir.awd.metier.ml;

/**
 * Modèle RETARD (partie de Ghali) : risque de retour en retard,
 * calculé au départ du véhicule (pick-up).
 */
public interface IRisqueRetardMetier {

    /** Renvoie null si aucun modèle n'est actif (prédiction « indisponible »). */
    PredictionRetard predire(Long idReservation);

    MetriquesModele entrainer();

    MetriquesModele dernieresMetriques();
}
