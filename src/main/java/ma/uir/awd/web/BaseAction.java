package ma.uir.awd.web;

import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;
import ma.uir.awd.metier.MetierException;

import org.apache.struts2.ServletActionContext;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * Classe mère de toutes les actions : accès à la session,
 * message « flash » (affiché une fois après une redirection)
 * et conversion des champs de formulaire.
 */
public abstract class BaseAction extends ActionSupport {

    public static final String SESSION_ID = "utilisateurId";
    public static final String SESSION_ROLE = "role";
    public static final String SESSION_NOM = "nomComplet";
    private static final String SESSION_FLASH = "flash";
    private static final String SESSION_JETON = "jetonCsrf";
    private static final SecureRandom ALEATOIRE = new SecureRandom();

    /** Jeton anti-CSRF renvoyé par les formulaires sensibles (champ caché « jeton »). */
    private String jeton;

    public static final String ROLE_CLIENT = "CLIENT";
    public static final String ROLE_AGENT = "AGENT";
    public static final String ROLE_ADMIN = "ADMIN";

    protected Map<String, Object> session() {
        return ActionContext.getContext().getSession();
    }

    protected Long utilisateurId() {
        return (Long) session().get(SESSION_ID);
    }

    /** Message de succès affiché sur la page suivante (après redirection). */
    protected void flash(String message) {
        session().put(SESSION_FLASH, message);
    }

    /** Lu une seule fois par l'en-tête des pages, puis effacé. */
    public String getFlash() {
        Object m = session().remove(SESSION_FLASH);
        return m == null ? null : m.toString();
    }

    public String getRole() {
        return (String) session().get(SESSION_ROLE);
    }

    public String getNomComplet() {
        return (String) session().get(SESSION_NOM);
    }

    /** Message d'erreur métier affiché en haut de la page. */
    protected String erreur(MetierException e, String resultat) {
        addActionError(e.getMessage());
        return resultat;
    }

    // ------------------------------------------------------------ Sécurité

    /**
     * Jeton anti-CSRF de la session (créé à la première demande).
     * Les JSP le mettent dans un champ caché : un site tiers ne peut pas le connaître,
     * donc il ne peut pas déclencher une suppression à la place de l'utilisateur connecté.
     */
    public String getJetonCsrf() {
        Object j = session().get(SESSION_JETON);
        if (j == null) {
            byte[] octets = new byte[32];
            ALEATOIRE.nextBytes(octets);
            j = Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
            session().put(SESSION_JETON, j);
        }
        return j.toString();
    }

    public void setJeton(String jeton) {
        this.jeton = jeton;
    }

    /**
     * À appeler au début de toute action qui modifie ou supprime des données sensibles :
     * la requête doit être un POST (pas un simple lien) et porter le bon jeton anti-CSRF.
     */
    protected void verifierRequeteSecurisee() {
        String methode = ServletActionContext.getRequest().getMethod();
        if (!"POST".equalsIgnoreCase(methode)) {
            throw new MetierException("Action refusée : elle doit être envoyée par un formulaire (POST).");
        }
        Object attendu = session().get(SESSION_JETON);
        boolean valide = attendu != null && jeton != null && MessageDigest.isEqual(
                attendu.toString().getBytes(StandardCharsets.UTF_8), jeton.getBytes(StandardCharsets.UTF_8));
        if (!valide) {
            throw new MetierException("Action refusée : jeton de sécurité invalide. Rechargez la page et recommencez.");
        }
    }

    // ------------------------------------------------------------ Conversions

    protected static boolean vide(String s) {
        return s == null || s.isBlank();
    }

    protected static LocalDate date(String valeur, String champ) {
        if (vide(valeur)) {
            return null;
        }
        try {
            return LocalDate.parse(valeur.trim());
        } catch (DateTimeParseException e) {
            throw new MetierException("Date invalide pour « " + champ + " ».");
        }
    }

    protected static Integer entier(String valeur, String champ) {
        if (vide(valeur)) {
            return null;
        }
        try {
            return Integer.valueOf(valeur.trim());
        } catch (NumberFormatException e) {
            throw new MetierException("Nombre entier attendu pour « " + champ + " ».");
        }
    }

    protected static Long entierLong(String valeur, String champ) {
        if (vide(valeur)) {
            return null;
        }
        try {
            return Long.valueOf(valeur.trim());
        } catch (NumberFormatException e) {
            throw new MetierException("Identifiant invalide pour « " + champ + " ».");
        }
    }

    protected static BigDecimal decimal(String valeur, String champ) {
        if (vide(valeur)) {
            return null;
        }
        try {
            return new BigDecimal(valeur.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new MetierException("Nombre attendu pour « " + champ + " ».");
        }
    }
}
