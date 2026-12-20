
package ma.uir.awd.dao;

import ma.uir.awd.model.Location;
import ma.uir.awd.model.StatutLocation;
import org.hibernate.Session;

import java.util.Collections;
import java.util.List;

public class LocationDaoImpl
        extends GenericDaoImpl<Location, Long>
        implements ILocationDao {

    @Override
    public List<Location> findByAgent(Long idAgent) {

        if (idAgent == null) {
            return Collections.emptyList();
        }

        boolean shared = hasActiveTransaction();
        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            return session.createQuery(
                            "FROM Location l " +
                                    "WHERE l.agent.id = :idAgent " +
                                    "ORDER BY l.dateDepart DESC",
                            Location.class
                    )
                    .setParameter("idAgent", idAgent)
                    .getResultList();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la récupération des locations de l'agent.",
                    e);
        } finally {
            if (!shared) {
                session.close();
            }
        }
    }

    @Override
    public List<Location> findEnCours() {

        boolean shared = hasActiveTransaction();
        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            return session.createQuery(
                            "SELECT l FROM Location l " +
                                    "JOIN FETCH l.reservation r " +
                                    "JOIN FETCH r.client " +
                                    "JOIN FETCH r.vehicule " +
                                    "WHERE l.statut = :statut " +
                                    "ORDER BY l.dateRetourPrevue ASC",
                            Location.class
                    )
                    .setParameter("statut", StatutLocation.EN_COURS)
                    .getResultList();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la récupération des locations en cours.",
                    e);
        } finally {
            if (!shared) {
                session.close();
            }
        }
    }

    @Override
    public Boolean existeLocationEnRetard(Long idVehicule) {

        if (idVehicule == null) {
            return false;
        }

        boolean shared = hasActiveTransaction();
        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            Long count = session.createQuery(
                            "SELECT COUNT(l) FROM Location l " +
                                    "WHERE l.reservation.vehicule.id = :idVehicule " +
                                    "AND l.statut = :statut " +
                                    "AND l.dateRetourPrevue < CURRENT_DATE",
                            Long.class
                    )
                    .setParameter("idVehicule", idVehicule)
                    .setParameter("statut", StatutLocation.EN_COURS)
                    .uniqueResult();

            return count != null && count > 0;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la vérification des locations en retard.",
                    e);
        } finally {
            if (!shared) {
                session.close();
            }
        }
    }

    @Override
    public List<Location> findTerminees() {

        boolean shared = hasActiveTransaction();
        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            return session.createQuery(
                            "FROM Location l " +
                                    "WHERE l.statut = :statut " +
                                    "ORDER BY l.dateRetourEffective DESC",
                            Location.class
                    )
                    .setParameter("statut", StatutLocation.TERMINEE)
                    .getResultList();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la récupération des locations terminées.",
                    e);
        } finally {
            if (!shared) {
                session.close();
            }
        }
    }
    @Override
    public List<Location> findTermineesPourEntrainement() {
        boolean shared = hasActiveTransaction();
        Session session = shared ? HibernateUtil.getCurrentSession() : getSession();
        try {
            return session.createQuery(
                            "SELECT l FROM Location l " +
                                    "JOIN FETCH l.reservation r " +
                                    "JOIN FETCH r.client " +
                                    "JOIN FETCH r.vehicule v " +
                                    "JOIN FETCH v.categorie " +
                                    "WHERE l.statut = :statut " +
                                    "ORDER BY l.dateDepart ASC",
                            Location.class)
                    .setParameter("statut", StatutLocation.TERMINEE)
                    .getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la lecture des locations pour l'entraînement.", e);
        } finally {
            if (!shared) {
                session.close();
            }
        }
    }

    @Override
    public List<Location> findTermineesByClient(Long idClient) {
        if (idClient == null) {
            return Collections.emptyList();
        }
        boolean shared = hasActiveTransaction();
        Session session = shared ? HibernateUtil.getCurrentSession() : getSession();
        try {
            return session.createQuery(
                            "SELECT l FROM Location l " +
                                    "WHERE l.reservation.client.id = :idClient " +
                                    "AND l.statut = :statut " +
                                    "ORDER BY l.dateDepart ASC",
                            Location.class)
                    .setParameter("idClient", idClient)
                    .setParameter("statut", StatutLocation.TERMINEE)
                    .getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la lecture de l'historique du client.", e);
        } finally {
            if (!shared) {
                session.close();
            }
        }
    }

    private static final String SELECT_DETAILLE =
            "SELECT l FROM Location l " +
            "JOIN FETCH l.reservation r " +
            "JOIN FETCH r.client " +
            "JOIN FETCH r.vehicule v " +
            "JOIN FETCH v.categorie " +
            "JOIN FETCH l.agent ";

    @Override
    public List<Location> findHistoriqueAgent(Long idAgent) {
        if (idAgent == null) {
            return Collections.emptyList();
        }
        return lire(session -> session.createQuery(
                        SELECT_DETAILLE + "WHERE l.agent.id = :idAgent ORDER BY l.dateDepart DESC",
                        Location.class)
                .setParameter("idAgent", idAgent)
                .getResultList(), "Erreur lors de la récupération de l'historique de l'agent.");
    }

    @Override
    public List<Location> findToutes(StatutLocation statut, int max) {
        return lire(session -> {
            org.hibernate.query.Query<Location> q = session.createQuery(
                    SELECT_DETAILLE + (statut == null ? "" : "WHERE l.statut = :statut ")
                            + "ORDER BY l.dateDepart DESC", Location.class);
            if (statut != null) {
                q.setParameter("statut", statut);
            }
            return q.setMaxResults(max).getResultList();
        }, "Erreur lors de la récupération des locations.");
    }
}
