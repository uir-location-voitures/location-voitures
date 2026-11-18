
package ma.uir.awd.dao;

import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.StatutReservation;

import org.hibernate.LockOptions;
import org.hibernate.Session;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ReservationDaoImpl
        extends GenericDaoImpl<Reservation, Long>
        implements IReservationDao {

    private static final List<StatutReservation> STATUTS_ACTIFS =
            Arrays.asList(
                    StatutReservation.EN_ATTENTE,
                    StatutReservation.CONFIRMEE,
                    StatutReservation.CONVERTIE
            );

    /**
     * Retrieves all reservations belonging to a client.
     */
    @Override
    public List<Reservation> findByClient(Long idClient) {

        if (idClient == null) {
            return Collections.emptyList();
        }

        boolean shared = hasActiveTransaction();

        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            return session.createQuery(
                            "FROM Reservation r " +
                                    "WHERE r.client.id = :idClient " +
                                    "ORDER BY r.dateCreation DESC",
                            Reservation.class
                    )
                    .setParameter("idClient", idClient)
                    .getResultList();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la récupération des réservations du client.",
                    e
            );

        } finally {
            if (!shared) {
                session.close();
            }
        }
    }

    /**
     * Retrieves a reservation with a pessimistic write lock.
     *
     * An active transaction is mandatory.
     * The transaction is managed by the métier layer.
     */
    @Override
    public Reservation findByIdPourMiseAJour(Long id) {

        if (id == null) {
            return null;
        }

        Session session = HibernateUtil.getCurrentSession();

        try {
            return session.get(
                    Reservation.class,
                    id,
                    LockOptions.UPGRADE
            );

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors du verrouillage de la réservation.",
                    e
            );
        }
    }

    /**
     * Checks whether an active reservation overlaps
     * the requested period [debut, fin[.
     */
    @Override
    public boolean existeConflit(
            Long idVehicule,
            LocalDate debut,
            LocalDate fin) {

        if (idVehicule == null || debut == null || fin == null
                || !fin.isAfter(debut)) {

            throw new IllegalArgumentException(
                    "Les paramètres de la période sont invalides."
            );
        }

        boolean shared = hasActiveTransaction();

        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            Long nombre = session.createQuery(
                            "SELECT COUNT(r) " +
                                    "FROM Reservation r " +
                                    "WHERE r.vehicule.id = :idVehicule " +
                                    "AND r.statut IN (:statuts) " +
                                    "AND r.dateDebut < :fin " +
                                    "AND r.dateFin > :debut",
                            Long.class
                    )
                    .setParameter("idVehicule", idVehicule)
                    .setParameterList("statuts", STATUTS_ACTIFS)
                    .setParameter("debut", debut)
                    .setParameter("fin", fin)
                    .uniqueResult();

            return nombre != null && nombre > 0;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la vérification des conflits de réservation.",
                    e
            );

        } finally {
            if (!shared) {
                session.close();
            }
        }
    }

    /**
     * Counts active reservations belonging to a client.
     *
     * Active statuses:
     * EN_ATTENTE, CONFIRMEE and CONVERTIE.
     */
    @Override
    public Integer compterEnCoursParClient(Long idClient) {

        if (idClient == null) {
            return 0;
        }

        boolean shared = hasActiveTransaction();

        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            Long nombre = session.createQuery(
                            "SELECT COUNT(r) " +
                                    "FROM Reservation r " +
                                    "WHERE r.client.id = :idClient " +
                                    "AND r.statut IN (:statuts)",
                            Long.class
                    )
                    .setParameter("idClient", idClient)
                    .setParameterList("statuts", STATUTS_ACTIFS)
                    .uniqueResult();

            return nombre != null ? nombre.intValue() : 0;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors du comptage des réservations du client.",
                    e
            );

        } finally {
            if (!shared) {
                session.close();
            }
        }
    }

    /**
     * Retrieves reservations awaiting agent validation.
     */
    @Override
    public List<Reservation> findEnAttente() {

        boolean shared = hasActiveTransaction();

        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            return session.createQuery(
                            "FROM Reservation r " +
                                    "WHERE r.statut = :statut " +
                                    "ORDER BY r.dateCreation ASC",
                            Reservation.class
                    )
                    .setParameter(
                            "statut",
                            StatutReservation.EN_ATTENTE
                    )
                    .getResultList();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la récupération des réservations en attente.",
                    e
            );

        } finally {
            if (!shared) {
                session.close();
            }
        }
    }

    /**
     * Retrieves reservations that have reached
     * a terminal status.
     */
    @Override
    public List<Reservation> findCloturees() {

        boolean shared = hasActiveTransaction();

        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            return session.createQuery(
                            "FROM Reservation r " +
                                    "WHERE r.statut IN (:statuts) " +
                                    "ORDER BY r.dateCreation DESC",
                            Reservation.class
                    )
                    .setParameterList(
                            "statuts",
                            Arrays.asList(
                                    StatutReservation.REFUSEE,
                                    StatutReservation.ANNULEE,
                                    StatutReservation.EXPIREE
                            )
                    )
                    .getResultList();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la récupération des réservations clôturées.",
                    e
            );

        } finally {
            if (!shared) {
                session.close();
            }
        }
    }
}
