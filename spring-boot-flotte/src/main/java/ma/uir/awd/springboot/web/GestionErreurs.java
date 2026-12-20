package ma.uir.awd.springboot.web;

import ma.uir.awd.metier.MetierException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/** Une règle métier refusée devient une réponse 400 avec le message en JSON. */
@RestControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(MetierException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> regleMetier(MetierException e) {
        return Map.of("erreur", e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> valeurInvalide(IllegalArgumentException e) {
        return Map.of("erreur", "Valeur invalide : " + e.getMessage());
    }
}
