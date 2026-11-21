package ma.uir.awd.web;

import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;
import ma.uir.awd.metier.MetierException;

import java.math.BigDecimal;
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
