package ma.uir.awd.metier.ml;

import ma.uir.awd.metier.MetierException;
import ma.uir.awd.model.TypeModele;
import weka.classifiers.Classifier;
import weka.core.Instances;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Sauvegarde et rechargement des modèles entraînés (fichiers .model, hors du dépôt Git). */
public final class PersistanceModele {

    private PersistanceModele() {
    }

    /** Ce qui est écrit sur disque : le modèle, l'en-tête des attributs et le seuil de décision. */
    public static final class ModeleSauvegarde implements Serializable {
        private static final long serialVersionUID = 1L;

        private final Classifier modele;
        private final Instances entete;
        private final double seuil;

        public ModeleSauvegarde(Classifier modele, Instances entete, double seuil) {
            this.modele = modele;
            this.entete = entete;
            this.seuil = seuil;
        }

        public Classifier getModele() { return modele; }
        public Instances getEntete() { return entete; }
        public double getSeuil() { return seuil; }
    }

    /** -Dia.dir=..., sinon variable AWD_MODELES_DIR, sinon ~/location-voitures/modeles. */
    public static Path dossier() {
        String d = System.getProperty("ia.dir");
        if (d == null || d.isBlank()) {
            d = System.getenv("AWD_MODELES_DIR");
        }
        if (d == null || d.isBlank()) {
            return Paths.get(System.getProperty("user.home"), "location-voitures", "modeles");
        }
        return Paths.get(d);
    }

    public static String sauvegarder(TypeModele type, ModeleSauvegarde modele) {
        try {
            Files.createDirectories(dossier());
            String horodatage = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            Path fichier = dossier().resolve(type.name().toLowerCase() + "_" + horodatage + ".model");
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(fichier))) {
                out.writeObject(modele);
            }
            return fichier.toString();
        } catch (IOException e) {
            throw new MetierException("Impossible d'enregistrer le modèle : " + e.getMessage(), e);
        }
    }

    public static ModeleSauvegarde charger(String chemin) {
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(Paths.get(chemin)))) {
            return (ModeleSauvegarde) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new MetierException("Impossible de charger le modèle " + chemin + " : " + e.getMessage(), e);
        }
    }
}