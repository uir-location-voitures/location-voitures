package ma.uir.awd.dao;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Fournit l'unique SessionFactory de l'application (membres statiques,
 * soulignés dans le diagramme 05). Elle est construite une seule fois,
 * à partir de src/main/resources/hibernate.cfg.xml.
 *
 * Pour pointer vers une autre base sans modifier le fichier (tests),
 * lancer la JVM avec -Ddb.url=jdbc:mysql://hote:port/location_voitures
 */
public final class HibernateUtil {

    private static final SessionFactory sessionFactory = construire();

    private HibernateUtil() {
    }

    private static SessionFactory construire() {
        try {
            Configuration configuration = new Configuration().configure("hibernate.cfg.xml");
            String url = System.getProperty("db.url");
            if (url != null && !url.isBlank()) {
                configuration.setProperty("hibernate.connection.url", url);
            }
            return configuration.buildSessionFactory();
        } catch (Exception e) {
            throw new ExceptionInInitializerError("Impossible de créer la SessionFactory : " + e.getMessage());
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void fermer() {
        sessionFactory.close();
    }
}
