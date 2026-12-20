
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

    @Override
    public long compterHistorique(Long idUtilisateur) {
        return lire(session -> {
            long total = 0;
            String[] requetes = {
                    "SELECT COUNT(r) FROM Reservation r WHERE r.client.id = :id",
                    "SELECT COUNT(r) FROM Reservation r WHERE r.agent.id = :id",
                    "SELECT COUNT(l) FROM Location l WHERE l.agent.id = :id",
                    "SELECT COUNT(m) FROM ModelePrediction m WHERE m.administrateur.id = :id"
            };
            for (String hql : requetes) {
                total += session.createQuery(hql, Long.class)
                        .setParameter("id", idUtilisateur)
                        .getSingleResult();
            }
            return total;
        }, "Erreur lors du comptage de l'historique de l'utilisateur.");
    }

    @Override
    public long compterAdministrateursActifs() {
        return lire(session -> session.createQuery(
                        "SELECT COUNT(a) FROM Administrateur a WHERE a.actif = true", Long.class)
                .getSingleResult(), "Erreur lors du comptage des administrateurs.");
    }
}
