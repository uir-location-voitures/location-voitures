package ma.uir.awd.metier.ml;

import ma.uir.awd.model.Reservation;

/**
 * VERSION PROVISOIRE — à remplacer par Ghali (Weka, Random Forest).
 * Tant qu'aucun modèle n'est entraîné, la prédiction est « indisponible » (null),
 * ce qui permet à la couche métier et aux pages de fonctionner dès maintenant.
 */
public class FiabiliteMetierImpl extends ModeleIAAbstrait implements IFiabiliteMetier {

    @Override
    public ScoreFiabilite evaluer(Reservation reservation) {
        return null;
    }

    @Override
    public MetriquesModele entrainer() {
        throw new UnsupportedOperationException("Entraînement du modèle FIABILITE pas encore implémenté.");
    }

    @Override
    public MetriquesModele dernieresMetriques() {
        return null;
    }
}
