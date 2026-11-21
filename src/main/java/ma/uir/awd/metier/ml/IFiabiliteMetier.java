package ma.uir.awd.metier.ml;

import ma.uir.awd.model.Reservation;

/**
 * Modèle FIABILITE (partie de Ghali) : aide l'agent à repérer
 * les clients non sérieux au moment de valider une réservation.
 */
public interface IFiabiliteMetier {

    /** Renvoie null si aucun modèle n'est actif (prédiction « indisponible »). */
    ScoreFiabilite evaluer(Reservation reservation);

    MetriquesModele entrainer();

    MetriquesModele dernieresMetriques();
}
