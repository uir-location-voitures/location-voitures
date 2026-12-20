
package ma.uir.awd.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.util.List;

public abstract class GenericDaoImpl<T, ID>
        implements IGenericDao<T, ID> {

    protected final Class<T> classeEntite;

    @SuppressWarnings("unchecked")
    protected GenericDaoImpl() {
        ParameterizedType type =
                (ParameterizedType) getClass().getGenericSuperclass();

        this.classeEntite =
                (Class<T>) type.getActualTypeArguments()[0];
    }

    protected Session getSession() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    protected boolean hasActiveTransaction() {
        try {
            HibernateUtil.getCurrentSession();
            return true;
        } catch (IllegalStateException e) {
            return false;
        }
    }

    @Override
    public T save(T entity) {
        Transaction transaction = null;

        try {
            if (hasActiveTransaction()) {
                HibernateUtil.getCurrentSession().persist(entity);
                return entity;
            }

            try (Session session = getSession()) {
                transaction = session.beginTransaction();
                session.persist(entity);
                transaction.commit();
                return entity;
            }

        } catch (Exception e) {
            rollback(transaction);
            throw new RuntimeException(
                    "Erreur lors de l'enregistrement de "
                            + classeEntite.getSimpleName(), e);
        }
    }

    @Override
    public T update(T entity) {
        Transaction transaction = null;

        try {
            if (hasActiveTransaction()) {
                return (T) HibernateUtil.getCurrentSession().merge(entity);
            }

            try (Session session = getSession()) {
                transaction = session.beginTransaction();
                T resultat = (T) session.merge(entity);
                transaction.commit();
                return resultat;
            }

        } catch (Exception e) {
            rollback(transaction);
            throw new RuntimeException(
                    "Erreur lors de la modification de "
                            + classeEntite.getSimpleName(), e);
        }
    }

    @Override
    public void delete(ID id) {
        Transaction transaction = null;

        try {
            if (hasActiveTransaction()) {
                Session session = HibernateUtil.getCurrentSession();
                T entity = session.get(
                        classeEntite, (Serializable) id);

                if (entity != null) {
                    session.remove(entity);
                }
                return;
            }

            try (Session session = getSession()) {
                transaction = session.beginTransaction();

                T entity = session.get(
                        classeEntite, (Serializable) id);

                if (entity != null) {
                    session.remove(entity);
                }

                transaction.commit();
            }

        } catch (Exception e) {
            rollback(transaction);
            throw new RuntimeException(
                    "Erreur lors de la suppression de "
                            + classeEntite.getSimpleName(), e);
        }
    }

    @Override
    public T findById(ID id) {
        if (hasActiveTransaction()) {
            return HibernateUtil.getCurrentSession().get(
                    classeEntite, (Serializable) id);
        }

        try (Session session = getSession()) {
            return session.get(classeEntite, (Serializable) id);
        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la recherche de "
                            + classeEntite.getSimpleName(), e);
        }
    }

    @Override
    public List<T> findAll() {
        if (hasActiveTransaction()) {
            return HibernateUtil.getCurrentSession()
                    .createQuery(
                            "FROM " + classeEntite.getName(),
                            classeEntite
                    ).getResultList();
        }

        try (Session session = getSession()) {
            return session.createQuery(
                    "FROM " + classeEntite.getName(),
                    classeEntite
            ).getResultList();
        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la récupération de "
                            + classeEntite.getSimpleName(), e);
        }
    }

    private void rollback(Transaction transaction) {
        if (transaction != null && transaction.isActive()) {
            transaction.rollback();
        }
    }

    /**
     * Exécute une requête de lecture : dans la transaction métier en cours
     * s'il y en a une, sinon dans une session ouverte puis fermée ici.
     */
    protected <R> R lire(java.util.function.Function<Session, R> requete, String messageErreur) {
        boolean partagee = hasActiveTransaction();
        Session session = partagee ? HibernateUtil.getCurrentSession() : getSession();
        try {
            return requete.apply(session);
        } catch (RuntimeException e) {
            throw new RuntimeException(messageErreur, e);
        } finally {
            if (!partagee) {
                session.close();
            }
        }
    }
}
