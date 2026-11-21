package ma.uir.awd.metier.ml;

/**
 * VERSION PROVISOIRE — à remplacer par Ghali (Weka, Random Forest).
 * Tant qu'aucun modèle n'est entraîné, la prédiction est « indisponible » (null).
 */
public class RisqueRetardMetierImpl extends ModeleIAAbstrait implements IRisqueRetardMetier {

    @Override
    public PredictionRetard predire(Long idReservation) {
        return null;
    }

    @Override
    public MetriquesModele entrainer() {
        throw new UnsupportedOperationException("Entraînement du modèle RETARD pas encore implémenté.");
    }

    @Override
    public MetriquesModele dernieresMetriques() {
        return null;
    }
}
