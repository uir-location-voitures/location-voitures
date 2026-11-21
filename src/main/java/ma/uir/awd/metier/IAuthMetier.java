package ma.uir.awd.metier;

import ma.uir.awd.model.Client;
import ma.uir.awd.model.Utilisateur;

public interface IAuthMetier {

    /** Crée le compte d'un client (mot de passe haché en BCrypt). */
    Client inscrireClient(Client client, String motDePasse);

    /** Renvoie l'utilisateur si l'email et le mot de passe sont corrects et le compte actif. */
    Utilisateur authentifier(String email, String motDePasse);
}
