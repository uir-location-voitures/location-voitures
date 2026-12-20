
package ma.uir.awd.dao;

import ma.uir.awd.model.ModelePrediction;
import ma.uir.awd.model.TypeModele;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class ModelePredictionDaoImpl
        extends GenericDaoImpl<ModelePrediction, Long>
        implements IModelePredictionDao {

    @Override
    public ModelePrediction findActif(TypeModele type) {

        if (type == null) {
            return null;
        }

        boolean shared = hasActiveTransaction();
        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        try {
            List<ModelePrediction> resultats =
                    session.createQuery(
                                    "FROM ModelePrediction m " +
                                            "WHERE m.typeModele = :type " +
                                            "AND m.actif = true " +
                                            "ORDER BY m.dateEntrainement DESC",
                                    ModelePrediction.class
                            )
                            .setParameter("type", type)
                            .setMaxResults(1)
                            .getResultList();

            return resultats.isEmpty() ? null : resultats.get(0);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la recherche du modèle actif.",
                    e);
        } finally {
            if (!shared) {
                session.close();
            }
        }
    }

    @Override
    public void desactiverActif(TypeModele type) {

        if (type == null) {
            throw new IllegalArgumentException(
                    "Le type du modèle est obligatoire.");
        }

        boolean shared = hasActiveTransaction();
        Session session = shared
                ? HibernateUtil.getCurrentSession()
                : getSession();

        Transaction transaction = null;

        try {
            if (!shared) {
                transaction = session.beginTransaction();
            }

            session.createQuery(
                            "UPDATE ModelePrediction m " +
                                    "SET m.actif = false " +
                                    "WHERE m.typeModele = :type " +
                                    "AND m.actif = true"
                    )
                    .setParameter("type", type)
                    .executeUpdate();

            if (!shared) {
                transaction.commit();
            }

        } catch (Exception e) {

            if (!shared && transaction != null
                    && transaction.isActive()) {
                transaction.rollback();
            }

            throw new RuntimeException(
                    "Erreur lors de la désactivation des modèles actifs.",
                    e);

        } finally {
            if (!shared) {
                session.close();
            }
        }
    }
    @Override
    public ModelePrediction findDernier(TypeModele type) {
        if (type == null) {
            return null;
        }
        boolean shared = hasActiveTransaction();
        Session session = shared ? HibernateUtil.getCurrentSession() : getSession();
        try {
            List<ModelePrediction> resultats = session.createQuery(
                            "FROM ModelePrediction m WHERE m.typeModele = :type " +
                                    "ORDER BY m.dateEntrainement DESC",
                            ModelePrediction.class)
                    .setParameter("type", type)
                    .setMaxResults(1)
                    .getResultList();
            return resultats.isEmpty() ? null : resultats.get(0);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recherche du dernier modèle.", e);
        } finally {
            if (!shared) {
                session.close();
            }
        }
    }
}
