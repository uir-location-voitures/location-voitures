package ma.uir.awd.metier.ml;

/** Résultat du modèle RETARD : risque que la voiture soit rendue en retard. */
public class PredictionRetard {

    private final double probabiliteRetard;
    private final String niveau;

    public PredictionRetard(double probabiliteRetard) {
        this.probabiliteRetard = probabiliteRetard;
        this.niveau = NiveauRisque.depuis(probabiliteRetard);
    }

    public double getProbabiliteRetard() {
        return probabiliteRetard;
    }

    /** FAIBLE, MOYEN ou ELEVE. */
    public String getNiveau() {
        return niveau;
    }
}
