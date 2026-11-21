package ma.uir.awd.metier;

/**
 * Erreur de règle métier : le message est destiné à l'utilisateur
 * (affiché tel quel dans la page JSP).
 * Exemple : « Ce véhicule est déjà réservé sur cette période. »
 */
public class MetierException extends RuntimeException {

    public MetierException(String message) {
        super(message);
    }

    public MetierException(String message, Throwable cause) {
        super(message, cause);
    }
}
