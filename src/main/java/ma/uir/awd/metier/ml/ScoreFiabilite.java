package ma.uir.awd.metier.ml;

import java.util.ArrayList;
import java.util.List;

/** Résultat du modèle FIABILITE : risque qu'une réservation ne soit pas honorée. */
public class ScoreFiabilite {

    private final double probabiliteNonHonoree;
    private final String niveau;
    private final List<String> facteurs;

    public ScoreFiabilite(double probabiliteNonHonoree, List<String> facteurs) {
        this.probabiliteNonHonoree = probabiliteNonHonoree;
        this.niveau = NiveauRisque.depuis(probabiliteNonHonoree);
        this.facteurs = facteurs == null ? new ArrayList<>() : facteurs;
    }

    public double getProbabiliteNonHonoree() {
        return probabiliteNonHonoree;
    }

    /** FAIBLE, MOYEN ou ELEVE. */
    public String getNiveau() {
        return niveau;
    }

    /** Raisons lisibles par l'agent (ex. « 2 annulations passées »). */
    public List<String> getFacteurs() {
        return facteurs;
    }
}
