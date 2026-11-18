
package ma.uir.awd.dao;

import ma.uir.awd.model.Equipement;
import org.hibernate.Session;

import java.util.Collections;
import java.util.List;

public class EquipementDaoImpl
        extends GenericDaoImpl<Equipement, Long>
        implements IEquipementDao {

    @Override
    public List<Equipement> findByIds(List<Long> ids) {

        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }

        boolean shared = hasActiveTransaction();
        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            return session.createQuery(
                            "FROM Equipement e WHERE e.id IN (:ids)",
                            Equipement.class
                    )
                    .setParameterList("ids", ids)
                    .getResultList();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la récupération des équipements.",
                    e
            );
        } finally {
            if (!shared) {
                session.close();
            }
        }
    }
}
