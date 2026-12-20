package ma.uir.awd.metier.ml;

public interface IRisqueRetardMetier {

    /** Renvoie null si aucun modèle n'est actif (prédiction « indisponible »). */
    PredictionRetard predire(Long idReservation);

    MetriquesModele entrainer(Long idAdministrateur);

    MetriquesModele dernieresMetriques();
}