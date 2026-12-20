package ma.uir.awd.metier.ml;

import ma.uir.awd.metier.MetierException;
import weka.classifiers.Classifier;
import weka.classifiers.rules.OneR;
import weka.classifiers.trees.RandomForest;
import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instances;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Entraîne et évalue un modèle : découpage chronologique 80/20, seuil choisi sur
 * une validation prise DANS le train, métriques sur le test, comparées à une baseline.
 */
public final class EvaluateurModele {

    public static final double PART_TRAIN = 0.80;
    public static final double PART_VALIDATION = 0.20;   // part du train réservée au choix du seuil
    public static final int NB_ARBRES = 100;
    public static final int GRAINE = 42;
    private static final int MIN_EXEMPLES = 200;
    private static final int MIN_PAR_CLASSE = 20;

    private EvaluateurModele() {
    }

    /** Une ligne du jeu de données : variables, classe (true = cas à risque), date pour l'ordre chronologique. */
    public static final class Exemple {
        public final LocalDateTime date;
        public final double[] x;
        public final boolean positif;

        public Exemple(LocalDateTime date, double[] x, boolean positif) {
            this.date = date;
            this.x = x;
            this.positif = positif;
        }
    }

    public static final class Resultat {
        private final MetriquesModele metriques;
        private final Classifier modele;
        private final Instances entete;
        private final double seuil;

        Resultat(MetriquesModele metriques, Classifier modele, Instances entete, double seuil) {
            this.metriques = metriques;
            this.modele = modele;
            this.entete = entete;
            this.seuil = seuil;
        }

        public MetriquesModele getMetriques() { return metriques; }
        public Classifier getModele() { return modele; }
        public Instances getEntete() { return entete; }
        public double getSeuil() { return seuil; }
    }

    public static Resultat evaluer(List<Exemple> exemples, String[] noms) {
        verifier(exemples);

        List<Exemple> tries = new ArrayList<>(exemples);
        tries.sort(Comparator.comparing((Exemple e) -> e.date));

        int n = tries.size();
        int nTrain = (int) Math.floor(n * PART_TRAIN);
        List<Exemple> train = tries.subList(0, nTrain);
        List<Exemple> test = tries.subList(nTrain, n);

        // 1) Choix du seuil : modèle entraîné sur 80 % du train, validé sur les 20 % suivants
        int nAjuste = (int) Math.floor(nTrain * (1 - PART_VALIDATION));
        Instances ajuste = construire(noms, train.subList(0, nAjuste));
        Instances validation = construire(noms, train.subList(nAjuste, nTrain));
        Classifier provisoire = foret(ajuste);
        double seuil = meilleurSeuil(reels(validation), probas(provisoire, validation));

        // 2) Modèle final sur tout le train, mesuré UNE fois sur le test
        Instances dataTrain = construire(noms, train);
        Instances dataTest = construire(noms, test);
        Classifier modele = foret(dataTrain);
        boolean[] yTest = reels(dataTest);
        double[] prf = prf(yTest, predire(probas(modele, dataTest), seuil));

        // 3) Baseline : la meilleure entre « toujours positif » et OneR
        double positifs = 0;
        for (boolean y : yTest) {
            if (y) positifs++;
        }
        double tauxPositif = positifs / yTest.length;
        double f1ToujoursPositif = tauxPositif == 0 ? 0 : 2 * tauxPositif / (1 + tauxPositif);
        double f1OneR = f1OneR(dataTrain, dataTest, yTest);
        double f1Baseline = Math.max(f1ToujoursPositif, f1OneR);

        MetriquesModele m = new MetriquesModele(prf[0], prf[1], prf[2], f1Baseline);
        m.setTailleTrain(train.size());
        m.setTailleTest(test.size());
        return new Resultat(m, modele, new Instances(dataTrain, 0), seuil);
    }

    // ------------------------------------------------------------ Weka

    static Instances construire(String[] noms, List<Exemple> exemples) {
        ArrayList<Attribute> attributs = new ArrayList<>();
        for (String nom : noms) {
            attributs.add(new Attribute(nom));
        }
        attributs.add(new Attribute("classe", Arrays.asList("NON", "OUI")));
        Instances data = new Instances("donnees", attributs, exemples.size());
        data.setClassIndex(noms.length);
        for (Exemple e : exemples) {
            double[] v = new double[noms.length + 1];
            System.arraycopy(e.x, 0, v, 0, noms.length);
            v[noms.length] = e.positif ? 1.0 : 0.0;
            data.add(new DenseInstance(1.0, v));
        }
        return data;
    }

    private static Classifier foret(Instances data) {
        try {
            RandomForest rf = new RandomForest();
            rf.setNumIterations(NB_ARBRES);
            rf.setSeed(GRAINE);
            rf.setMaxDepth(10);
            rf.buildClassifier(data);
            return rf;
        } catch (Exception e) {
            throw new MetierException("Échec de l'entraînement : " + e.getMessage(), e);
        }
    }

    private static double f1OneR(Instances train, Instances test, boolean[] yTest) {
        try {
            OneR oneR = new OneR();
            oneR.buildClassifier(train);
            boolean[] pred = new boolean[yTest.length];
            for (int i = 0; i < pred.length; i++) {
                pred[i] = oneR.classifyInstance(test.instance(i)) == 1.0;
            }
            return prf(yTest, pred)[2];
        } catch (Exception e) {
            return 0;   // baseline indisponible : « toujours positif » restera la référence
        }
    }

    private static double[] probas(Classifier c, Instances data) {
        try {
            double[] p = new double[data.numInstances()];
            for (int i = 0; i < p.length; i++) {
                p[i] = c.distributionForInstance(data.instance(i))[1];
            }
            return p;
        } catch (Exception e) {
            throw new MetierException("Échec de la prédiction : " + e.getMessage(), e);
        }
    }

    private static boolean[] reels(Instances data) {
        boolean[] y = new boolean[data.numInstances()];
        for (int i = 0; i < y.length; i++) {
            y[i] = data.instance(i).classValue() == 1.0;
        }
        return y;
    }

    // ------------------------------------------------------------ Métriques

    static boolean[] predire(double[] probas, double seuil) {
        boolean[] pred = new boolean[probas.length];
        for (int i = 0; i < pred.length; i++) {
            pred[i] = probas[i] >= seuil;
        }
        return pred;
    }

    /** @return {précision, rappel, F1} de la classe positive. */
    static double[] prf(boolean[] reels, boolean[] pred) {
        int vp = 0, fp = 0, fn = 0;
        for (int i = 0; i < reels.length; i++) {
            if (pred[i] && reels[i]) vp++;
            else if (pred[i]) fp++;
            else if (reels[i]) fn++;
        }
        double precision = vp + fp == 0 ? 0 : (double) vp / (vp + fp);
        double rappel = vp + fn == 0 ? 0 : (double) vp / (vp + fn);
        double f1 = precision + rappel == 0 ? 0 : 2 * precision * rappel / (precision + rappel);
        return new double[]{precision, rappel, f1};
    }

    /** Seuil (0,05 à 0,95) qui maximise le F1 sur la validation ; 0,5 si rien ne se détache. */
    static double meilleurSeuil(boolean[] reels, double[] probas) {
        double meilleur = 0.5;
        double meilleurF1 = 0;
        for (int k = 5; k <= 95; k++) {
            double seuil = k / 100.0;
            double f1 = prf(reels, predire(probas, seuil))[2];
            if (f1 > meilleurF1) {
                meilleurF1 = f1;
                meilleur = seuil;
            }
        }
        return meilleur;
    }

    private static void verifier(List<Exemple> exemples) {
        if (exemples == null || exemples.size() < MIN_EXEMPLES) {
            throw new MetierException("Pas assez de données pour entraîner (minimum " + MIN_EXEMPLES + ").");
        }
        long positifs = exemples.stream().filter(e -> e.positif).count();
        long negatifs = exemples.size() - positifs;
        if (positifs < MIN_PAR_CLASSE || negatifs < MIN_PAR_CLASSE) {
            throw new MetierException("Données déséquilibrées : il faut au moins " + MIN_PAR_CLASSE
                    + " exemples de chaque classe.");
        }
    }
}