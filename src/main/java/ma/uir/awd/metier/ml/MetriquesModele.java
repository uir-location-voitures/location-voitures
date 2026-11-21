package ma.uir.awd.metier.ml;

/** Métriques d'un modèle sur le jeu de test, comparées à la baseline. */
public class MetriquesModele {

    private double precision;
    private double rappel;
    private double f1;
    private double f1Baseline;
    private int tailleTrain;
    private int tailleTest;

    public MetriquesModele() {
    }

    public MetriquesModele(double precision, double rappel, double f1, double f1Baseline) {
        this.precision = precision;
        this.rappel = rappel;
        this.f1 = f1;
        this.f1Baseline = f1Baseline;
    }

    /** Le modèle n'est activé que s'il bat la baseline. */
    public boolean battBaseline() {
        return f1 > f1Baseline;
    }

    public double getPrecision() {
        return precision;
    }

    public void setPrecision(double precision) {
        this.precision = precision;
    }

    public double getRappel() {
        return rappel;
    }

    public void setRappel(double rappel) {
        this.rappel = rappel;
    }

    public double getF1() {
        return f1;
    }

    public void setF1(double f1) {
        this.f1 = f1;
    }

    public double getF1Baseline() {
        return f1Baseline;
    }

    public void setF1Baseline(double f1Baseline) {
        this.f1Baseline = f1Baseline;
    }

    public int getTailleTrain() {
        return tailleTrain;
    }

    public void setTailleTrain(int tailleTrain) {
        this.tailleTrain = tailleTrain;
    }

    public int getTailleTest() {
        return tailleTest;
    }

    public void setTailleTest(int tailleTest) {
        this.tailleTest = tailleTest;
    }

    @Override
    public String toString() {
        return String.format("Metriques{precision=%.3f, rappel=%.3f, f1=%.3f, f1Baseline=%.3f, train=%d, test=%d}",
                precision, rappel, f1, f1Baseline, tailleTrain, tailleTest);
    }
}
