package ma.uir.awd.metier.ml;

/** Traduit une probabilité en niveau affiché à l'agent. */
public final class NiveauRisque {

    private NiveauRisque() {
    }

    public static String depuis(double probabilite) {
        if (probabilite >= 0.5) {
            return "ELEVE";
        }
        if (probabilite >= 0.2) {
            return "MOYEN";
        }
        return "FAIBLE";
    }
}
