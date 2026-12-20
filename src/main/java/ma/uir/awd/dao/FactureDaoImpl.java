
package ma.uir.awd.dao;

import ma.uir.awd.model.Facture;
import org.hibernate.Session;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FactureDaoImpl
        extends GenericDaoImpl<Facture, Long>
        implements IFactureDao {

    @Override
    public List<Facture> findByClient(Long idClient) {

        if (idClient == null) {
            return Collections.emptyList();
        }

        boolean shared = hasActiveTransaction();
        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            return session.createQuery(
                            "SELECT f FROM Facture f " +
                                    "JOIN FETCH f.location l " +
                                    "JOIN FETCH l.reservation r " +
                                    "JOIN FETCH r.vehicule " +
                                    "WHERE r.client.id = :idClient " +
                                    "ORDER BY f.dateEmission DESC",
                            Facture.class
                    )
                    .setParameter("idClient", idClient)
                    .getResultList();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la récupération des factures du client.",
                    e);
        } finally {
            if (!shared) {
                session.close();
            }
        }
    }

    @Override
    public Map<String, Double> revenuParMois(Integer annee) {

        if (annee == null) {
            throw new IllegalArgumentException(
                    "L'année est obligatoire.");
        }

        boolean shared = hasActiveTransaction();
        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            List<Object[]> resultats = session.createQuery(
                            "SELECT MONTH(f.dateEmission), SUM(f.montantTtc) " +
                                    "FROM Facture f " +
                                    "WHERE YEAR(f.dateEmission) = :annee " +
                                    "GROUP BY MONTH(f.dateEmission) " +
                                    "ORDER BY MONTH(f.dateEmission)",
                            Object[].class
                    )
                    .setParameter("annee", annee)
                    .getResultList();

            Map<String, Double> revenus = new LinkedHashMap<>();

            for (Object[] ligne : resultats) {
                Integer mois = ((Number) ligne[0]).intValue();
                Double montant = ((Number) ligne[1]).doubleValue();

                revenus.put(
                        String.format("%04d-%02d", annee, mois),
                        montant
                );
            }

            return revenus;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors du calcul des revenus mensuels.",
                    e);
        } finally {
            if (!shared) {
                session.close();
            }
        }
    }

    @Override
    public Map<String, Double> revenuParCategorie(
            LocalDate debut,
            LocalDate fin) {

        if (debut == null || fin == null || !fin.isAfter(debut)) {
            throw new IllegalArgumentException(
                    "La période demandée est invalide.");
        }

        boolean shared = hasActiveTransaction();
        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            List<Object[]> resultats = session.createQuery(
                            "SELECT f.location.reservation.vehicule.categorie.libelle, " +
                                    "SUM(f.montantTtc) " +
                                    "FROM Facture f " +
                                    "WHERE f.dateEmission >= :debut " +
                                    "AND f.dateEmission < :fin " +
                                    "GROUP BY f.location.reservation.vehicule.categorie.libelle " +
                                    "ORDER BY f.location.reservation.vehicule.categorie.libelle",
                            Object[].class
                    )
                    .setParameter("debut", debut.atStartOfDay())
                    .setParameter("fin", fin.atStartOfDay())
                    .getResultList();

            Map<String, Double> revenus = new LinkedHashMap<>();

            for (Object[] ligne : resultats) {
                revenus.put(
                        (String) ligne[0],
                        ((Number) ligne[1]).doubleValue()
                );
            }

            return revenus;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors du calcul des revenus par catégorie.",
                    e);
        } finally {
            if (!shared) {
                session.close();
            }
        }
    }

    @Override
    public Facture findDetail(Long idFacture) {
        if (idFacture == null) {
            return null;
        }
        return lire(session -> session.createQuery(
                        "SELECT f FROM Facture f " +
                        "JOIN FETCH f.location l " +
                        "JOIN FETCH l.agent " +
                        "JOIN FETCH l.reservation r " +
                        "JOIN FETCH r.client " +
                        "JOIN FETCH r.vehicule v " +
                        "JOIN FETCH v.categorie " +
                        "WHERE f.id = :id", Facture.class)
                .setParameter("id", idFacture)
                .getResultStream().findFirst().orElse(null), "Erreur lors du chargement de la facture.");
    }

    @Override
    public List<Facture> findByLocations(List<Long> idsLocations) {
        if (idsLocations == null || idsLocations.isEmpty()) {
            return Collections.emptyList();
        }
        return lire(session -> session.createQuery(
                        "SELECT f FROM Facture f JOIN FETCH f.location l WHERE l.id IN (:ids)", Facture.class)
                .setParameterList("ids", idsLocations)
                .getResultList(), "Erreur lors de la récupération des factures.");
    }
}
