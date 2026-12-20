package ma.uir.awd.dao;

import ma.uir.awd.model.Administrateur;
import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.StatutReservation;
import ma.uir.awd.model.Utilisateur;
import ma.uir.awd.model.Vehicule;
import org.hibernate.Session;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Vérifie les requêtes importantes de la couche DAO (diagramme 05)
 * sur la base peuplée (schema.sql + seed.sql).
 * Aucun test n'écrit dans la base.
 * Le test est ignoré si la base n'est pas joignable (XAMPP arrêté).
 */
@org.junit.jupiter.api.condition.EnabledIfSystemProperty(named = "db.url",
        matches = "\\Qjdbc:mysql://127.0.0.1:3307/awd_isole_01a29434?useSSL=false&serverTimezone=Africa/Casablanca&allowPublicKeyRetrieval=true\\E")
class DaoTest {

    private static final String URL = System.getProperty("db.url");

    private final ReservationDaoImpl reservationDao = new ReservationDaoImpl();
    private final VehiculeDaoImpl vehiculeDao = new VehiculeDaoImpl();
    private final LocationDaoImpl locationDao = new LocationDaoImpl();
    private final FactureDaoImpl factureDao = new FactureDaoImpl();
    private final UtilisateurDaoImpl utilisateurDao = new UtilisateurDaoImpl();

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

    private Session ouvrir() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    // ------------------------------------------------------------ Réservations

    @Test
    void fileAttenteAgent() {
        long attendu;
        try (Session s = ouvrir()) {
            attendu = s.createQuery("select count(r) from Reservation r where r.statut = :st", Long.class)
                    .setParameter("st", StatutReservation.EN_ATTENTE).getSingleResult();
        }
        List<Reservation> file = reservationDao.findEnAttente();
        assertEquals(attendu, file.size());
        assertFalse(file.isEmpty());
        // Session fermée : client et véhicule doivent quand même être lisibles (JOIN FETCH)
        Reservation premiere = file.get(0);
        assertNotNull(premiere.getClient().getNomComplet());
        assertNotNull(premiere.getVehicule().getCategorie().getLibelle());
        System.out.println("File d'attente agent : " + file.size() + " réservation(s), la plus ancienne : "
                + premiere + " | " + premiere.getClient().getNomComplet());
    }

    @Test
    void conflitDeDates() {
        Reservation r;
        try (Session s = ouvrir()) {
            r = s.createQuery("select r from Reservation r join fetch r.vehicule where r.statut = :st order by r.id",
                            Reservation.class).setParameter("st", StatutReservation.CONFIRMEE)
                    .setMaxResults(1).getSingleResult();
        }
        Long idVehicule = r.getVehicule().getId();

        // Même période qu'une réservation confirmée : conflit
        assertTrue(reservationDao.existeConflit(idVehicule, r.getDateDebut(), r.getDateFin()));
        // Période qui chevauche d'un seul jour : conflit
        assertTrue(reservationDao.existeConflit(idVehicule, r.getDateFin().minusDays(1), r.getDateFin().plusDays(3)));
        // Période lointaine, libre : pas de conflit
        assertFalse(reservationDao.existeConflit(idVehicule, LocalDate.of(2030, 1, 10), LocalDate.of(2030, 1, 15)));
        // Période invalide (fin <= début) : refusée
        assertThrows(IllegalArgumentException.class,
                () -> reservationDao.existeConflit(idVehicule, LocalDate.of(2030, 1, 15), LocalDate.of(2030, 1, 10)));
        System.out.println("Conflit détecté sur " + r.getVehicule().getLibelle() + " du "
                + r.getDateDebut() + " au " + r.getDateFin());
    }

    @Test
    void limiteParClientNeCompteQueLesReservationsEnCours() {
        Long idClient;
        long enCours;
        try (Session s = ouvrir()) {
            // Client ayant le plus de réservations CONVERTIES (anciennes locations)
            idClient = s.createQuery("select r.client.id from Reservation r where r.statut = :st "
                            + "group by r.client.id order by count(r) desc", Long.class)
                    .setParameter("st", StatutReservation.CONVERTIE).setMaxResults(1).getSingleResult();
            enCours = s.createQuery("select count(r) from Reservation r where r.client.id = :c "
                            + "and r.statut in (:st)", Long.class)
                    .setParameter("c", idClient)
                    .setParameterList("st", List.of(StatutReservation.EN_ATTENTE, StatutReservation.CONFIRMEE))
                    .getSingleResult();
        }
        int compte = reservationDao.compterEnCoursParClient(idClient);
        // Les locations passées (CONVERTIE) ne doivent pas bloquer un client fidèle
        assertEquals(enCours, compte);
        assertTrue(compte <= 2, "Un client ne peut pas dépasser 2 réservations en cours");
        System.out.println("Client " + idClient + " : " + compte + " réservation(s) en cours");
    }

    @Test
    void reservationsClotureesPourLeModeleFiabilite() {
        List<Reservation> cloturees = reservationDao.findCloturees();
        Set<StatutReservation> permis = EnumSet.of(
                StatutReservation.CONVERTIE, StatutReservation.ANNULEE, StatutReservation.EXPIREE);
        assertTrue(cloturees.size() >= 1000);
        long nonHonorees = 0;
        for (Reservation r : cloturees) {
            assertTrue(permis.contains(r.getStatut()), "Statut inattendu : " + r.getStatut());
            if (r.getStatut() != StatutReservation.CONVERTIE) {
                nonHonorees++;
            }
        }
        // Ordre chronologique (pour le découpage train/test 80/20)
        assertFalse(cloturees.get(0).getDateCreation().isAfter(cloturees.get(cloturees.size() - 1).getDateCreation()));
        double taux = 100.0 * nonHonorees / cloturees.size();
        assertTrue(taux > 0 && taux < 50);
        System.out.printf("Jeu fiabilité : %d réservations, %.1f %% non honorées%n", cloturees.size(), taux);
    }

    @Test
    void reservationsDuClient() {
        Long idClient;
        try (Session s = ouvrir()) {
            idClient = s.createQuery("select r.client.id from Reservation r order by r.id", Long.class)
                    .setMaxResults(1).getSingleResult();
        }
        List<Reservation> liste = reservationDao.findByClient(idClient);
        assertFalse(liste.isEmpty());
        // Session fermée : le véhicule doit être lisible (page « Mes réservations »)
        assertNotNull(liste.get(0).getVehicule().getLibelle());
    }

    // ------------------------------------------------------------ Véhicules

    @Test
    void verrouVehiculeDansUneTransaction() {
        // Même schéma que la couche métier : begin -> verrou -> commit/rollback
        HibernateUtil.beginTransaction();
        try {
            Vehicule v = vehiculeDao.findByIdPourMiseAJour(1L);
            assertNotNull(v);
            assertEquals(1L, v.getId());
            Reservation r = reservationDao.findByIdPourMiseAJour(1L);
            assertNotNull(r);
            System.out.println("Verrous FOR UPDATE obtenus sur " + v.getLibelle() + " et " + r);
        } finally {
            // Lecture seule : on annule, ce qui libère les verrous
            HibernateUtil.rollbackTransaction();
        }
    }

    @Test
    void rechercheParCategorieEtPrix() {
        CritereRecherche c = new CritereRecherche();
        c.setCategorieId(4L);
        c.setPrixMax(new BigDecimal("2000"));
        List<Vehicule> resultat = vehiculeDao.rechercher(c);
        assertFalse(resultat.isEmpty());
        for (Vehicule v : resultat) {
            assertEquals(4L, v.getCategorie().getId());
            assertTrue(v.getTarifJournalier().compareTo(new BigDecimal("2000")) <= 0);
        }
        System.out.println("Recherche SUV <= 2000 MAD : " + resultat.size() + " véhicule(s)");
    }

    // ------------------------------------------------------------ Locations

    @Test
    void locationEnRetardBloqueLeVehicule() {
        Long idVehiculeEnRetard;
        Long idVehiculeLibre;
        try (Session s = ouvrir()) {
            List<Location> enRetard = s.createQuery("select l from Location l join fetch l.reservation r "
                            + "join fetch r.vehicule where l.statut = 'EN_COURS' and l.dateRetourPrevue < current_date",
                    Location.class).setMaxResults(1).getResultList();
            assumeTrue(!enRetard.isEmpty(), "Aucune location en retard aujourd'hui");
            idVehiculeEnRetard = enRetard.get(0).getReservation().getVehicule().getId();
            idVehiculeLibre = s.createQuery("select v.id from Vehicule v where not exists ("
                    + "select l from Location l where l.reservation.vehicule = v and l.statut = 'EN_COURS') "
                    + "order by v.id", Long.class).setMaxResults(1).getSingleResult();
        }
        assertTrue(locationDao.existeLocationEnRetard(idVehiculeEnRetard));
        assertFalse(locationDao.existeLocationEnRetard(idVehiculeLibre));
        System.out.println("Véhicule " + idVehiculeEnRetard + " bloqué (location en retard), véhicule "
                + idVehiculeLibre + " libre");
    }

    @Test
    void locationsEnCoursEtTerminees() {
        List<Location> enCours = locationDao.findEnCours();
        List<Location> terminees = locationDao.findTerminees();
        assertFalse(enCours.isEmpty());
        assertTrue(terminees.size() >= 1000);
        System.out.println("Locations : " + enCours.size() + " en cours, " + terminees.size() + " terminées");
    }

    // ------------------------------------------------------------ Factures

    @Test
    void chiffreAffairesParMois() {
        Map<String, Double> parMois = factureDao.revenuParMois(2025);
        assertEquals(12, parMois.size());
        double total = parMois.values().stream().mapToDouble(Double::doubleValue).sum();
        double attendu;
        try (Session s = ouvrir()) {
            attendu = s.createQuery("select sum(f.montantTtc) from Facture f where year(f.dateEmission) = 2025",
                    BigDecimal.class).getSingleResult().doubleValue();
        }
        assertEquals(attendu, total, 0.01);
        System.out.println("CA TTC 2025 : " + String.format("%.2f", total) + " MAD | " + parMois);
    }

    @Test
    void chiffreAffairesParCategorie() {
        Map<String, Double> parCategorie = factureDao.revenuParCategorie(
                LocalDate.of(2025, 1, 1), LocalDate.of(2026, 1, 1));
        assertFalse(parCategorie.isEmpty());
        assertTrue(parCategorie.size() <= 5);
        System.out.println("CA TTC 2025 par catégorie : " + parCategorie);
    }

    // ------------------------------------------------------------ Utilisateurs

    @Test
    void connexionParEmail() {
        Utilisateur admin = utilisateurDao.findByEmail("admin@agence.ma");
        assertTrue(admin instanceof Administrateur);
        assertTrue(admin.verifierMotDePasse("admin123"));
    }
}
