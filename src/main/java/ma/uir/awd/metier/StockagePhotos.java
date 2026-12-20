package ma.uir.awd.metier;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.regex.Pattern;

/**
 * Stockage des photos de véhicules sur le disque (hors du .war, pour ne pas
 * les perdre à chaque redéploiement). Dossier, par ordre de priorité :
 *  1. propriété système -Dphotos.dir
 *  2. variable d'environnement AWD_PHOTOS_DIR
 *  3. ~/location-voitures/photos
 * Seul le nom du fichier est enregistré en base (colonne vehicule.photo).
 */
public final class StockagePhotos {

    private static final Logger LOG = LogManager.getLogger(StockagePhotos.class);

    /** Taille maximale d'une photo : 2 Mo. */
    public static final long TAILLE_MAX = 2L * 1024 * 1024;

    /** Noms de fichiers produits par cette classe uniquement (aucun « ../ » possible). */
    private static final Pattern NOM_VALIDE = Pattern.compile("vehicule-\\d+-\\d+\\.(jpg|png|webp)");

    private StockagePhotos() {
    }

    public static Path dossier() {
        String chemin = System.getProperty("photos.dir");
        if (chemin == null || chemin.isBlank()) {
            chemin = System.getenv("AWD_PHOTOS_DIR");
        }
        if (chemin == null || chemin.isBlank()) {
            chemin = Paths.get(System.getProperty("user.home"), "location-voitures", "photos").toString();
        }
        return Paths.get(chemin).toAbsolutePath().normalize();
    }

    /**
     * Vérifie le fichier envoyé (taille, type réel lu dans les premiers octets)
     * et le copie dans le dossier des photos.
     * @return le nom du fichier enregistré
     */
    public static String enregistrer(Long idVehicule, File fichier) {
        if (fichier == null || !fichier.isFile()) {
            throw new MetierException("Aucune photo reçue.");
        }
        if (fichier.length() == 0 || fichier.length() > TAILLE_MAX) {
            throw new MetierException("La photo doit faire au plus 2 Mo.");
        }
        // On ne fait pas confiance au nom ni au type annoncés par le navigateur :
        // on lit la signature du fichier.
        String extension = detecterExtension(fichier);
        if (extension == null) {
            throw new MetierException("Format de photo non accepté : utilisez JPG, PNG ou WEBP.");
        }
        String nom = "vehicule-" + idVehicule + "-" + System.currentTimeMillis() + "." + extension;
        try {
            Path dossier = dossier();
            Files.createDirectories(dossier);
            Files.copy(fichier.toPath(), dossier.resolve(nom), StandardCopyOption.REPLACE_EXISTING);
            return nom;
        } catch (IOException e) {
            throw new MetierException("Impossible d'enregistrer la photo sur le serveur.", e);
        }
    }

    /** Fichier d'une photo enregistrée, ou null si le nom est invalide ou le fichier absent. */
    public static File fichier(String nom) {
        if (nom == null || !NOM_VALIDE.matcher(nom).matches()) {
            return null;
        }
        Path dossier = dossier();
        Path chemin = dossier.resolve(nom).normalize();
        if (!chemin.startsWith(dossier) || !Files.isRegularFile(chemin)) {
            return null;
        }
        return chemin.toFile();
    }

    public static void supprimer(String nom) {
        File f = fichier(nom);
        if (f != null) {
            try {
                Files.deleteIfExists(f.toPath());
            } catch (IOException e) {
                LOG.warn("Photo {} non supprimée : {}", nom, e.getMessage());
            }
        }
    }

    /** Type MIME d'une photo d'après son extension (pour l'envoyer au navigateur). */
    public static String typeMime(String nom) {
        if (nom.endsWith(".png")) {
            return "image/png";
        }
        if (nom.endsWith(".webp")) {
            return "image/webp";
        }
        return "image/jpeg";
    }

    private static String detecterExtension(File fichier) {
        byte[] t = new byte[12];
        int lus;
        try (InputStream in = Files.newInputStream(fichier.toPath())) {
            lus = in.readNBytes(t, 0, t.length);
        } catch (IOException e) {
            return null;
        }
        if (lus >= 3 && (t[0] & 0xFF) == 0xFF && (t[1] & 0xFF) == 0xD8 && (t[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (lus >= 8 && (t[0] & 0xFF) == 0x89 && t[1] == 'P' && t[2] == 'N' && t[3] == 'G') {
            return "png";
        }
        if (lus >= 12 && t[0] == 'R' && t[1] == 'I' && t[2] == 'F' && t[3] == 'F'
                && t[8] == 'W' && t[9] == 'E' && t[10] == 'B' && t[11] == 'P') {
            return "webp";
        }
        return null;
    }
}
