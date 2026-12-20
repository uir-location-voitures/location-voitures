package ma.uir.awd.model;

import ma.uir.awd.dao.HibernateUtil;
import org.hibernate.Session;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Vérifie que les entités JPA correspondent à la base peuplée (schema.sql + seed.sql).
 * Le test est ignoré si la base n'est pas joignable (par exemple XAMPP arrêté).
 */
@org.junit.jupiter.api.condition.EnabledIfSystemProperty(named = "db.url",
        matches = "\\Qjdbc:mysql://127.0.0.1:3307/awd_isole_01a29434?useSSL=false&serverTimezone=Africa/Casablanca&allowPublicKeyRetrieval=true\\E")
class MappingTest {

    private static final String URL = System.getProperty("db.url");

    @BeforeAll
    static void baseJoignable() {
        boolean ok;
        try (Connection c = DriverManager.getConnection(URL, "root", "")) {
            if (!"awd_isole_01a29434".equals(c.getCatalog())) throw new AssertionError("Base non isolée");
            ok = c.isValid(2);
        } catch (Exception e) {
            ok = false;
        }
        assumeTrue(ok, "Base isolée non joignable : test ignoré");
        System.setProperty("db.url", URL);
    }

    private long compter(Session s, String entite) {
        return s.createQuery("select count(e) from " + entite + " e", Long.class).getSingleResult();
    }

    @Test
    void volumesDuPeuplement() {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            assertTrue(compter(s, "Client") >= 1000);
            assertEquals(8, compter(s, "Agent"));
            assertEquals(1, compter(s, "Administrateur"));
            assertTrue(compter(s, "Location") >= 1000);
            assertEquals(compter(s, "Utilisateur"), compter(s, "Client") + compter(s, "Agent") + compter(s, "Administrateur"));
        }
    }

    @Test
    void reservationAvecClientVehiculeEtEquipements() {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            List<Reservation> liste = s.createQuery(
                    "select r from Reservation r join fetch r.client join fetch r.vehicule v "
                            + "join fetch v.categorie where size(r.equipements) > 0 order by r.id",
                    Reservation.class).setMaxResults(10).getResultList();
            assertFalse(liste.isEmpty());
            for (Reservation r : liste) {
                assertNotNull(r.getClient().getEmail());
                assertNotNull(r.getVehicule().getCategorie().getLibelle());
                assertFalse(r.getEquipements().isEmpty());
                assertTrue(r.getNbJours() >= 1);
                System.out.println(r + " | " + r.getClient().getNomComplet() + " | "
                        + r.getVehicule().getLibelle() + " | " + r.getEquipements().size() + " équipement(s)");
            }
        }
    }

    @Test
    void factureCoherenteAvecSaLocation() {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            Facture f = s.createQuery("select f from Facture f join fetch f.location l join fetch l.reservation r "
                            + "join fetch r.vehicule where f.joursRetard > 0 order by f.id", Facture.class)
                    .setMaxResults(1).getSingleResult();
            Location l = f.getLocation();
            assertEquals(f.getJoursRetard().longValue(), l.getJoursRetard());
            assertEquals(0, f.getMontantHt().add(f.getMontantTva()).compareTo(f.getMontantTtc()));
            assertNotNull(l.getKmParcourus());
            System.out.println(f + " | retard " + l.getJoursRetard() + " j | km parcourus " + l.getKmParcourus()
                    + " | écart estimation " + l.getEcartKm());
        }
    }

    @Test
    void connexionAdministrateurBcrypt() {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            Utilisateur admin = s.createQuery("from Utilisateur u where u.email = :e", Utilisateur.class)
                    .setParameter("e", "admin@agence.ma").getSingleResult();
            assertTrue(admin instanceof Administrateur);
            assertTrue(admin.verifierMotDePasse("admin123"));
            assertFalse(admin.verifierMotDePasse("mauvais"));
        }
    }

    @Test
    void vehiculeEtSonHistoriqueDeMaintenance() {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            Vehicule v = s.createQuery("select v from Vehicule v left join fetch v.maintenances where v.id = 1",
                    Vehicule.class).getSingleResult();
            assertNotNull(v.getStatut());
            assertFalse(v.getMaintenances().isEmpty());
            Parametres p = s.get(Parametres.class, 1L);
            assertEquals(2, p.getMaxReservationsEnCours());
            System.out.println(v + " | " + v.getMaintenances().size() + " maintenance(s) | " + p);
        }
    }
}
