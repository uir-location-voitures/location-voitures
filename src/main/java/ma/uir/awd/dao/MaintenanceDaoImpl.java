
package ma.uir.awd.dao;

import ma.uir.awd.model.Maintenance;
import org.hibernate.Session;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

public class MaintenanceDaoImpl
        extends GenericDaoImpl<Maintenance, Long>
        implements IMaintenanceDao {

    @Override
    public List<Maintenance> findByVehicule(Long idVehicule) {

        if (idVehicule == null) {
            return Collections.emptyList();
        }

        boolean shared = hasActiveTransaction();
        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            return session.createQuery(
                            "FROM Maintenance m " +
                                    "WHERE m.vehicule.id = :idVehicule " +
                                    "ORDER BY m.dateDebut DESC",
                            Maintenance.class
                    )
                    .setParameter("idVehicule", idVehicule)
                    .getResultList();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la récupération des maintenances.",
                    e
            );
        } finally {
            if (!shared) {
                session.close();
            }
        }
    }

    @Override
    public Boolean existeChevauchement(
            Long idVehicule,
            LocalDate debut,
            LocalDate fin) {

        if (idVehicule == null || debut == null || fin == null
                || !fin.isAfter(debut)) {
            throw new IllegalArgumentException(
                    "Les paramètres de période sont invalides."
            );
        }

        boolean shared = hasActiveTransaction();
        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            Long count = session.createQuery(
                            "SELECT COUNT(m) FROM Maintenance m " +
                                    "WHERE m.vehicule.id = :idVehicule " +
                                    "AND m.dateDebut < :fin " +
                                    "AND (m.dateFin IS NULL OR m.dateFin > :debut)",
                            Long.class
                    )
                    .setParameter("idVehicule", idVehicule)
                    .setParameter("debut", debut)
                    .setParameter("fin", fin)
                    .uniqueResult();

            return count != null && count > 0;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la vérification des chevauchements.",
                    e
            );
        } finally {
            if (!shared) {
                session.close();
            }
        }
    }
}
