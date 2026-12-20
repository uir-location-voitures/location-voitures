package ma.uir.awd.web;

import ma.uir.awd.metier.ml.FiabiliteMetierImpl;
import ma.uir.awd.metier.ml.IFiabiliteMetier;
import ma.uir.awd.metier.ml.IRisqueRetardMetier;
import ma.uir.awd.metier.ml.MetriquesModele;
import ma.uir.awd.metier.ml.RisqueRetardMetierImpl;

/**
 * Administrateur : entraînement et métriques des deux modèles IA
 * (FIABILITE et RETARD). Le code des modèles est la partie de Ghali.
 */
public class ModeleAction extends BaseAction {

    private final IFiabiliteMetier fiabiliteMetier = new FiabiliteMetierImpl();
    private final IRisqueRetardMetier risqueRetardMetier = new RisqueRetardMetierImpl();

    private String type;
    private MetriquesModele metriquesFiabilite;
    private MetriquesModele metriquesRetard;

    public String modeles() {
        metriquesFiabilite = fiabiliteMetier.dernieresMetriques();
        metriquesRetard = risqueRetardMetier.dernieresMetriques();
        return SUCCESS;
    }

    public String entrainer() {
        try {
            Long idAdmin = utilisateurId();
            MetriquesModele m = "RETARD".equals(type)
                    ? risqueRetardMetier.entrainer(idAdmin)
                    : fiabiliteMetier.entrainer(idAdmin);
            flash(String.format("Modèle %s entraîné : F1 = %.3f (baseline %.3f) -> %s.",
                    "RETARD".equals(type) ? "RETARD" : "FIABILITE", m.getF1(), m.getF1Baseline(),
                    m.battBaseline() ? "activé" : "non activé (ne bat pas la baseline)"));
        } catch (RuntimeException e) {
            flash("Erreur : " + e.getMessage());
        }
        return SUCCESS;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public MetriquesModele getMetriquesFiabilite() { return metriquesFiabilite; }
    public MetriquesModele getMetriquesRetard() { return metriquesRetard; }
}
