package ma.uir.awd.metier.ml;

import ma.uir.awd.model.Reservation;

public interface IFiabiliteMetier {

    /** Renvoie null si aucun modèle n'est actif (prédiction « indisponible »). */
    ScoreFiabilite evaluer(Reservation reservation);

    MetriquesModele entrainer(Long idAdministrateur);

    MetriquesModele dernieresMetriques();
}