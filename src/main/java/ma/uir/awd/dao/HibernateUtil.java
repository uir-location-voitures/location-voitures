
package ma.uir.awd.dao;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public final class HibernateUtil {

    private static final SessionFactory sessionFactory = construire();

    private static final ThreadLocal<Session> currentSession =
            new ThreadLocal<>();

    private static final ThreadLocal<Transaction> currentTransaction =
            new ThreadLocal<>();

    private HibernateUtil() {
    }

    private static SessionFactory construire() {
        try {
            Configuration configuration =
                    new Configuration().configure("hibernate.cfg.xml");

            String url = System.getProperty("db.url");

            if (url != null && !url.isBlank()) {
                configuration.setProperty(
                        "hibernate.connection.url", url);
            }

            return configuration.buildSessionFactory();

        } catch (Exception e) {
            // AFFICHE LA VRAIE ERREUR DANS LA CONSOLE
            e.printStackTrace();
            throw new ExceptionInInitializerError(
                    "Impossible de créer la SessionFactory : "
                            + e.getMessage());
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    /**
     * Starts one transaction for the current thread.
     */
    public static void beginTransaction() {
        if (currentTransaction.get() != null
                && currentTransaction.get().isActive()) {
            throw new IllegalStateException(
                    "Une transaction est déjà active.");
        }

        Session session = sessionFactory.openSession();

        try {
            Transaction transaction = session.beginTransaction();

            currentSession.set(session);
            currentTransaction.set(transaction);

        } catch (Exception e) {
            session.close();
            throw e;
        }
    }

    /**
     * Returns the session associated with the current transaction.
     */
    public static Session getCurrentSession() {
        Session session = currentSession.get();

        if (session == null || !session.isOpen()
                || currentTransaction.get() == null
                || !currentTransaction.get().isActive()) {
            throw new IllegalStateException(
                    "Aucune transaction Hibernate active dans ce thread.");
        }

        return session;
    }

    /**
     * Commits the current transaction and closes its session.
     */
    public static void commitTransaction() {
        Transaction transaction = currentTransaction.get();

        if (transaction == null) {
            throw new IllegalStateException(
                    "Aucune transaction à valider.");
        }

        try {
            transaction.commit();

        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw e;

        } finally {
            closeCurrentSession();
        }
    }

    /**
     * Rolls back the current transaction and closes its session.
     */
    public static void rollbackTransaction() {
        Transaction transaction = currentTransaction.get();

        try {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
        } finally {
            closeCurrentSession();
        }
    }

    private static void closeCurrentSession() {
        Session session = currentSession.get();

        try {
            if (session != null && session.isOpen()) {
                session.close();
            }
        } finally {
            currentTransaction.remove();
            currentSession.remove();
        }
    }

    public static void fermer() {
        rollbackTransactionIfActive();
        sessionFactory.close();
    }

    private static void rollbackTransactionIfActive() {
        if (currentTransaction.get() != null) {
            rollbackTransaction();
        }
    }
}
