package ma.uir.awd.dao;

import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.StatutReservation;

import org.hibernate.LockOptions;
import org.hibernate.Session;

import java.time.LocalDate;
import java.util.*;

public class ReservationDaoImpl
        extends GenericDaoImpl<Reservation, Long>
        implements IReservationDao {

    /**
     * Statuts qui OCCUPENT le véhicule sur la période :
     * utilisés pour la détection de conflit de dates.
     */
    private static final List<StatutReservation> STATUTS_OCCUPANTS =
            Arrays.asList(
                    StatutReservation.EN_ATTENTE,
                    StatutReservation.CONFIRMEE,
                    StatutReservation.CONVERTIE
            );

    /**
     * Statuts « en cours » pour la limite par client
     * (Parametres.maxReservationsEnCours) : une réservation CONVERTIE
     * est devenue une location, elle ne compte plus dans la limite.
     */
    private static final List<StatutReservation> STATUTS_EN_COURS =
            Arrays.asList(
                    StatutReservation.EN_ATTENTE,
                    StatutReservation.CONFIRMEE
            );

    /**
     * Statuts dont l'issue est connue pour le modèle de fiabilité :
     * CONVERTIE = honorée ; ANNULEE / EXPIREE = non honorée.
     * REFUSEE est exclue : c'est une décision de l'agent,
     * pas un comportement du client.
     */
    private static final List<StatutReservation> STATUTS_CLOTURES =
            Arrays.asList(
                    StatutReservation.CONVERTIE,
                    StatutReservation.ANNULEE,
                    StatutReservation.EXPIREE
            );

    /**
     * Réservations d'un client, avec véhicule et catégorie chargés
     * (affichage « Mes réservations » après fermeture de la session).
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
                            "SELECT r FROM Reservation r " +
                                    "JOIN FETCH r.vehicule v " +
                                    "JOIN FETCH v.categorie " +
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
     * Réservation verrouillée en écriture (SELECT ... FOR UPDATE).
     * Une transaction active est obligatoire : elle est gérée
     * par la couche métier.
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
     * Vrai si une réservation occupante chevauche la période [debut, fin[.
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
                    .setParameterList("statuts", STATUTS_OCCUPANTS)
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
     * Nombre de réservations EN COURS d'un client
     * (EN_ATTENTE et CONFIRMEE uniquement).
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
                    .setParameterList("statuts", STATUTS_EN_COURS)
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
     * File d'attente de l'agent : réservations EN_ATTENTE,
     * avec client, véhicule et catégorie chargés pour l'affichage.
     */
    @Override
    public List<Reservation> findEnAttente() {

        boolean shared = hasActiveTransaction();

        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            return session.createQuery(
                            "SELECT r FROM Reservation r " +
                                    "JOIN FETCH r.client " +
                                    "JOIN FETCH r.vehicule v " +
                                    "JOIN FETCH v.categorie " +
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
     * Réservations dont l'issue est connue (CONVERTIE, ANNULEE, EXPIREE) :
     * jeu de données du modèle de fiabilité, trié chronologiquement
     * pour le découpage train/test 80/20.
     */
    @Override
    public List<Reservation> findCloturees() {

        boolean shared = hasActiveTransaction();

        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            return session.createQuery(
                            "SELECT r FROM Reservation r " +
                                    "JOIN FETCH r.client " +
                                    "JOIN FETCH r.vehicule v " +
                                    "JOIN FETCH v.categorie " +
                                    "WHERE r.statut IN (:statuts) " +
                                    "ORDER BY r.dateCreation ASC",
                            Reservation.class
                    )
                    .setParameterList("statuts", STATUTS_CLOTURES)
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

    /**
     * Réservations CONFIRMEE, de la plus proche à la plus lointaine :
     * liste des départs à préparer par l'agent.
     */
    @Override
    public List<Reservation> findConfirmees() {

        boolean shared = hasActiveTransaction();

        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            return session.createQuery(
                            "SELECT r FROM Reservation r " +
                                    "JOIN FETCH r.client " +
                                    "JOIN FETCH r.vehicule v " +
                                    "JOIN FETCH v.categorie " +
                                    "WHERE r.statut = :statut " +
                                    "ORDER BY r.dateDebut ASC",
                            Reservation.class
                    )
                    .setParameter("statut", StatutReservation.CONFIRMEE)
                    .getResultList();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la récupération des réservations confirmées.",
                    e
            );

        } finally {
            if (!shared) {
                session.close();
            }
        }
    }
    @Override
    public Map<Long, Integer> compterEquipementsParReservation() {
        boolean shared = hasActiveTransaction();
        Session session = shared ? HibernateUtil.getCurrentSession() : getSession();
        try {
            List<Object[]> lignes = session.createQuery(
                    "SELECT r.id, COUNT(e) FROM Reservation r JOIN r.equipements e GROUP BY r.id",
                    Object[].class).getResultList();
            Map<Long, Integer> resultat = new HashMap<>();
            for (Object[] l : lignes) {
                resultat.put((Long) l[0], ((Long) l[1]).intValue());
            }
            return resultat;
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du comptage des équipements.", e);
        } finally {
            if (!shared) {
                session.close();
            }
        }
    }

    @Override
    public long compterParVehicule(Long idVehicule) {
        return lire(session -> session.createQuery(
                        "SELECT COUNT(r) FROM Reservation r WHERE r.vehicule.id = :id", Long.class)
                .setParameter("id", idVehicule)
                .getSingleResult(), "Erreur lors du comptage des réservations du véhicule.");
    }
}
