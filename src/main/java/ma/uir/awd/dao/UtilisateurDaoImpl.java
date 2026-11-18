
package ma.uir.awd.dao;

import ma.uir.awd.model.Utilisateur;
import org.hibernate.Session;

public class UtilisateurDaoImpl
        extends GenericDaoImpl<Utilisateur, Long>
        implements IUtilisateurDao {

    @Override
    public Utilisateur findByEmail(String email) {

        if (email == null || email.isBlank()) {
            return null;
        }

        try (Session session =
                     HibernateUtil.getSessionFactory().openSession()) {

            return session.createQuery(
                            "FROM Utilisateur u WHERE LOWER(u.email) = LOWER(:email)",
                            Utilisateur.class
                    )
                    .setParameter("email", email.trim())
                    .uniqueResult();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la recherche de l'utilisateur par email : "
                            + e.getMessage(), e);
        }
    }
}
