package ma.uir.awd.metier.ml;

import ma.uir.awd.dao.IModelePredictionDao;
import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.TransactionMetier;
import ma.uir.awd.metier.ml.EvaluateurModele.Exemple;
import ma.uir.awd.metier.ml.PersistanceModele.ModeleSauvegarde;
import ma.uir.awd.model.Administrateur;
import ma.uir.awd.model.ModelePrediction;
import ma.uir.awd.model.TypeModele;
import ma.uir.awd.model.Utilisateur;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Utils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Logique commune aux deux modèles : entraînement + enregistrement, chargement avec cache, prédiction. */
public abstract class ModeleIAAbstrait {

    private static final Logger LOG = LogManager.getLogger(ModeleIAAbstrait.class);
    private static final String ALGORITHME = "RandomForest (" + EvaluateurModele.NB_ARBRES + " arbres)";

    /** Partagé entre toutes les instances (Struts crée une action, donc un service, à chaque requête). */
    private static final Map<TypeModele, Charge> CACHE = new ConcurrentHashMap<>();

    private static final class Charge {
        final String chemin;
        final ModeleSauvegarde modele;

        Charge(String chemin, ModeleSauvegarde modele) {
            this.chemin = chemin;
            this.modele = modele;
        }
    }

    protected final IModelePredictionDao modeleDao;
    protected final IUtilisateurDao utilisateurDao;

    protected ModeleIAAbstrait(IModelePredictionDao modeleDao, IUtilisateurDao utilisateurDao) {
        this.modeleDao = modeleDao;
        this.utilisateurDao = utilisateurDao;
    }

    protected void verifierAdministrateur(Long idAdmin) {
        Utilisateur u = idAdmin == null ? null : utilisateurDao.findById(idAdmin);
        if (!(u instanceof Administrateur)) {
            throw new MetierException("Seul un administrateur peut entraîner un modèle.");
        }
    }

    /** Évalue, sauvegarde le fichier, enregistre la ligne modele_prediction ; activé seulement s'il bat la baseline. */
    protected MetriquesModele entrainerEtEnregistrer(TypeModele type, List<Exemple> exemples,
                                                     String[] noms, Long idAdmin) {
        EvaluateurModele.Resultat res = EvaluateurModele.evaluer(exemples, noms);
        MetriquesModele m = res.getMetriques();
        String chemin = PersistanceModele.sauvegarder(type,
                new ModeleSauvegarde(res.getModele(), res.getEntete(), res.getSeuil()));
        boolean actif = m.battBaseline();

        TransactionMetier.executer(() -> {
            Administrateur admin = (Administrateur) utilisateurDao.findById(idAdmin);
            if (actif) {
                modeleDao.desactiverActif(type);
            }
            ModelePrediction mp = new ModelePrediction();
            mp.setAdministrateur(admin);
            mp.setTypeModele(type);
            mp.setAlgorithme(ALGORITHME);
            mp.setDateEntrainement(LocalDateTime.now());
            mp.setCheminFichier(chemin);
            mp.setTailleTrain(m.getTailleTrain());
            mp.setTailleTest(m.getTailleTest());
            mp.setF1(m.getF1());
            mp.setPrecision(m.getPrecision());
            mp.setRappel(m.getRappel());
            mp.setF1Baseline(m.getF1Baseline());
            mp.setActif(actif);
            modeleDao.save(mp);
        });
        return m;
    }

    /** Modèle actif (rechargé seulement si le fichier actif a changé), ou null s'il n'y en a pas. */
    protected ModeleSauvegarde modeleActif(TypeModele type) {
        ModelePrediction mp = modeleDao.findActif(type);
        if (mp == null) {
            CACHE.remove(type);
            return null;
        }
        Charge c = CACHE.get(type);
        if (c != null && c.chemin.equals(mp.getCheminFichier())) {
            return c.modele;
        }
        try {
            ModeleSauvegarde m = PersistanceModele.charger(mp.getCheminFichier());
            CACHE.put(type, new Charge(mp.getCheminFichier(), m));
            return m;
        } catch (MetierException e) {
            LOG.warn("Modèle {} illisible : {}", type, e.getMessage());
            return null;
        }
    }

    /** Probabilité de la classe positive pour un vecteur de variables. */
    protected static double probabilite(ModeleSauvegarde m, double[] x) {
        int n = m.getEntete().numAttributes() - 1;
        if (x.length != n) {
            throw new IllegalStateException("Le modèle enregistré attend " + n
                    + " variables, il en reçoit " + x.length + " : ré-entraînez-le.");
        }
        double[] v = new double[n + 1];
        System.arraycopy(x, 0, v, 0, n);
        v[n] = Utils.missingValue();
        Instance inst = new DenseInstance(1.0, v);
        inst.setDataset(m.getEntete());
        try {
            return m.getModele().distributionForInstance(inst)[1];
        } catch (Exception e) {
            throw new IllegalStateException("Prédiction impossible : " + e.getMessage(), e);
        }
    }

    /** Métriques de l'entraînement le plus récent (actif ou non), pour la page admin. */
    protected MetriquesModele metriquesDuDernier(TypeModele type) {
        ModelePrediction mp = modeleDao.findDernier(type);
        if (mp == null) {
            return null;
        }
        MetriquesModele m = new MetriquesModele(mp.getPrecision(), mp.getRappel(), mp.getF1(), mp.getF1Baseline());
        m.setTailleTrain(mp.getTailleTrain());
        m.setTailleTest(mp.getTailleTest());
        return m;
    }
}