
package ma.uir.awd.dao;

import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.model.Vehicule;

import org.hibernate.LockMode;
import org.hibernate.Session;

import java.util.List;

public class VehiculeDaoImpl
        extends GenericDaoImpl<Vehicule, Long>
        implements IVehiculeDao {

    @Override
    public List<Vehicule> findByStatut(StatutVehicule statut) {

        if (statut == null) {
            return java.util.Collections.emptyList();
        }

        boolean sessionPartagee = hasActiveTransaction();

        try {
            Session session = sessionPartagee
                    ? HibernateUtil.getCurrentSession()
                    : getSession();

            try {
                return session.createQuery(
                                "FROM Vehicule v WHERE v.statut = :statut",
                                Vehicule.class
                        )
                        .setParameter("statut", statut)
                        .getResultList();

            } finally {
                if (!sessionPartagee) {
                    session.close();
                }
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la recherche des véhicules par statut.",
                    e);
        }
    }

    @Override
    public Vehicule findByIdPourMiseAJour(Long id) {
        // A pessimistic lock is meaningful only inside
        // the transaction that will perform the business operation.
        Session session = HibernateUtil.getCurrentSession();

        try {
            return session.createQuery(
                            "FROM Vehicule v WHERE v.id = :id",
                            Vehicule.class
                    )
                    .setParameter("id", id)
                    .setLockMode(javax.persistence.LockModeType.PESSIMISTIC_WRITE) // <--- C'EST ICI QUE ÇA CHANGE
                    .uniqueResult();

        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du verrouillage du véhicule.", e);
        }
    }

    @Override
    public List<Vehicule> rechercher(CritereRecherche criteres) {

        // JOIN FETCH : la catégorie est affichée dans les pages après fermeture de la session
        StringBuilder hql = new StringBuilder(
                "SELECT v FROM Vehicule v JOIN FETCH v.categorie WHERE 1 = 1"
        );

        if (criteres != null) {

            if (criteres.getCategorieId() != null) {
                hql.append(" AND v.categorie.id = :categorieId");
            }

            if (criteres.getCarburant() != null) {
                hql.append(" AND v.carburant = :carburant");
            }

            if (criteres.getBoite() != null) {
                hql.append(" AND v.boiteVitesse = :boite");
            }

            if (criteres.getPrixMin() != null) {
                hql.append(" AND v.tarifJournalier >= :prixMin");
            }

            if (criteres.getPrixMax() != null) {
                hql.append(" AND v.tarifJournalier <= :prixMax");
            }
        }

        hql.append(" ORDER BY v.categorie.id, v.tarifJournalier");

        boolean sessionPartagee = hasActiveTransaction();

        try {
            Session session = sessionPartagee
                    ? HibernateUtil.getCurrentSession()
                    : getSession();

            try {
                org.hibernate.query.Query<Vehicule> query =
                        session.createQuery(hql.toString(), Vehicule.class);

                if (criteres != null) {

                    if (criteres.getCategorieId() != null) {
                        query.setParameter(
                                "categorieId", criteres.getCategorieId());
                    }

                    if (criteres.getCarburant() != null) {
                        query.setParameter(
                                "carburant", criteres.getCarburant());
                    }

                    if (criteres.getBoite() != null) {
                        query.setParameter(
                                "boite", criteres.getBoite());
                    }

                    if (criteres.getPrixMin() != null) {
                        query.setParameter(
                                "prixMin", criteres.getPrixMin());
                    }

                    if (criteres.getPrixMax() != null) {
                        query.setParameter(
                                "prixMax", criteres.getPrixMax());
                    }
                }

                return query.getResultList();

            } finally {
                if (!sessionPartagee) {
                    session.close();
                }
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la recherche des véhicules.",
                    e);
        }
    }
}
