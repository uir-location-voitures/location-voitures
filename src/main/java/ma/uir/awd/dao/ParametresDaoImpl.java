
package ma.uir.awd.dao;

import ma.uir.awd.model.Parametres;
import org.hibernate.Session;

import java.util.List;

public class ParametresDaoImpl
        extends GenericDaoImpl<Parametres, Long>
        implements IParametresDao {

    @Override
    public Parametres get() {

        boolean shared = hasActiveTransaction();
        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            List<Parametres> resultats = session.createQuery(
                            "FROM Parametres p ORDER BY p.id ASC",
                            Parametres.class
                    )
                    .setMaxResults(1)
                    .getResultList();

            return resultats.isEmpty() ? null : resultats.get(0);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la récupération des paramètres.",
                    e);
        } finally {
            if (!shared) {
                session.close();
            }
        }
    }
}
