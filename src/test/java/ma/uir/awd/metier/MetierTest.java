package ma.uir.awd.metier;

import ma.uir.awd.dao.HibernateUtil;
import ma.uir.awd.model.Administrateur;
import ma.uir.awd.model.Agent;
import ma.uir.awd.model.Client;
import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.Equipement;
import ma.uir.awd.model.Facture;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Parametres;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.StatutLocation;
import ma.uir.awd.model.StatutReservation;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.model.Utilisateur;
import ma.uir.awd.model.Vehicule;
import org.hibernate.Session;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Teste les règles de la couche métier sur la vraie base.
 * - Les tests de refus n'écrivent rien (la transaction est annulée).
 * - Le scénario complet crée un client de test puis le supprime à la fin
 *   (nettoyage dans @AfterAll), et remet le véhicule dans son état initial.
 */
@org.junit.jupiter.api.condition.EnabledIfSystemProperty(named = "db.url",
        matches = "\\Qjdbc:mysql://127.0.0.1:3307/awd_isole_01a29434?useSSL=false&serverTimezone=Africa/Casablanca&allowPublicKeyRetrieval=true\\E")
class MetierTest {

    private static final String URL = System.getProperty("db.url");
    private static final String PREFIXE_EMAIL = "test.metier.";

    private static Long idVehiculeScenario;
    private static Integer kmInitialScenario;
    private static StatutVehicule statutInitialScenario;

    private final IAuthMetier authMetier = new AuthMetierImpl();
    private final IVehiculeMetier vehiculeMetier = new VehiculeMetierImpl();
    private final IReservationMetier reservationMetier = new ReservationMetierImpl();
    private final ILocationMetier locationMetier = new LocationMetierImpl();
    private final IFacturationMetier facturationMetier = new FacturationMetierImpl();
    private final IStatistiquesMetier statistiquesMetier = new StatistiquesMetierImpl();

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
        nettoyer();
    }

    @AfterAll
    static void fin() {
        // On ne ferme pas la SessionFactory : elle est partagée par toutes les classes
        // de test lancées ensemble (« Run All Tests »). Elle se ferme avec la JVM.
        nettoyer();
    }

    /** Supprime tout ce qu'a créé le scénario de test, et restaure le véhicule. */
    private static void nettoyer() {
        try (Connection c = DriverManager.getConnection(URL, "root", "")) {
            if (!"awd_isole_01a29434".equals(c.getCatalog())) throw new AssertionError("Base non isolée");
            String clients = "(SELECT id FROM utilisateur WHERE email LIKE '" + PREFIXE_EMAIL + "%')";
            String reservations = "(SELECT id FROM reservation WHERE client_id IN " + clients + ")";
            c.createStatement().executeUpdate("DELETE FROM facture WHERE location_id IN "
                    + "(SELECT id FROM location WHERE reservation_id IN " + reservations + ")");
            c.createStatement().executeUpdate("DELETE FROM location WHERE reservation_id IN " + reservations);
            c.createStatement().executeUpdate("DELETE FROM reservation_equipement WHERE reservation_id IN " + reservations);
            c.createStatement().executeUpdate("DELETE FROM reservation WHERE client_id IN " + clients);
            c.createStatement().executeUpdate("DELETE FROM client WHERE id IN " + clients);
            c.createStatement().executeUpdate("DELETE FROM utilisateur WHERE email LIKE '" + PREFIXE_EMAIL + "%'");
            if (idVehiculeScenario != null) {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE vehicule SET kilometrage = ?, statut = ? WHERE id = ?")) {
                    ps.setInt(1, kmInitialScenario);
                    ps.setString(2, statutInitialScenario.name());
                    ps.setLong(3, idVehiculeScenario);
                    ps.executeUpdate();
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Nettoyage impossible : " + e.getMessage(), e);
        }
    }

    private Session ouvrir() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    private Long premierAgent() {
        try (Session s = ouvrir()) {
            return s.createQuery("select a.id from Agent a order by a.id", Long.class)
                    .setMaxResults(1).getSingleResult();
        }
    }

    // ================================================================ Facturation (sans base)

    @Test
    void factureAvecRetardEtEquipement() {
        Vehicule v = new Vehicule();
        v.setTarifJournalier(new BigDecimal("300.00"));
        Equipement gps = new Equipement();
        gps.setId(1L);
        gps.setPrixJournalier(new BigDecimal("30.00"));
        Reservation r = new Reservation();
        r.setVehicule(v);
        r.setDateDebut(LocalDate.of(2026, 1, 5));
        r.setDateFin(LocalDate.of(2026, 1, 10));     // 5 jours
        r.ajouterEquipement(gps);
        Location l = new Location();
        l.setId(99L);
        l.setReservation(r);
        l.setDateRetourPrevue(LocalDate.of(2026, 1, 10));
        l.setDateRetourEffective(LocalDateTime.of(2026, 1, 12, 10, 0));   // 2 jours de retard
        Parametres p = new Parametres();
        p.setTauxTva(new BigDecimal("0.2000"));
        p.setTauxPenaliteRetard(new BigDecimal("0.5000"));

        Facture f = facturationMetier.calculerFacture(l, p);

        assertEquals(Integer.valueOf(5), f.getNbJours());
        assertEquals(new BigDecimal("1500.00"), f.getMontantLocation());     // 5 x 300
        assertEquals(new BigDecimal("150.00"), f.getMontantEquipements());   // 5 x 30
        assertEquals(Integer.valueOf(2), f.getJoursRetard());
        assertEquals(new BigDecimal("900.00"), f.getPenalitesRetard());      // 2 x 300 x 1,5
        assertEquals(new BigDecimal("2550.00"), f.getMontantHt());
        assertEquals(new BigDecimal("510.00"), f.getMontantTva());
        assertEquals(new BigDecimal("3060.00"), f.getMontantTtc());
        assertTrue(f.getNumero().matches("FAC-\\d{4}-000099"));
        System.out.println("Facture calculée : " + f.getNumero() + " | HT " + f.getMontantHt()
                + " | TVA " + f.getMontantTva() + " | TTC " + f.getMontantTtc());
    }

    @Test
    void factureRefuseeSiLocationNonCloturee() {
        Location l = new Location();
        l.setReservation(new Reservation());
        assertThrows(MetierException.class, () -> facturationMetier.calculerFacture(l, new Parametres()));
    }

    // ================================================================ Authentification

    @Test
    void connexionAdministrateur() {
        Utilisateur u = authMetier.authentifier("admin@agence.ma", "admin123");
        assertTrue(u instanceof Administrateur);
        MetierException e = assertThrows(MetierException.class,
                () -> authMetier.authentifier("admin@agence.ma", "mauvais"));
        assertEquals("Email ou mot de passe incorrect.", e.getMessage());
        assertThrows(MetierException.class, () -> authMetier.authentifier("inconnu@agence.ma", "admin123"));
    }

    @Test
    void inscriptionAvecEmailDejaUtiliseRefusee() {
        Client c = nouveauClient("admin@agence.ma", "PERMIS-DOUBLON");
        MetierException e = assertThrows(MetierException.class, () -> authMetier.inscrireClient(c, "secret123"));
        assertEquals("Un compte existe déjà avec cet email.", e.getMessage());
    }

    @Test
    void inscriptionMineurRefusee() {
        Client c = nouveauClient(PREFIXE_EMAIL + "mineur@exemple.ma", "PERMIS-MINEUR");
        c.setDateNaissance(LocalDate.now().minusYears(16));
        assertThrows(MetierException.class, () -> authMetier.inscrireClient(c, "secret123"));
    }

    // ================================================================ Réservations (refus)

    @Test
    void reservationDansLePasseRefusee() {
        MetierException e = assertThrows(MetierException.class, () -> reservationMetier.reserver(
                1L, 1L, LocalDate.now().minusDays(3), LocalDate.now().minusDays(1), 100, null));
        assertEquals("La date de début ne peut pas être dans le passé.", e.getMessage());
    }

    @Test
    void reservationSansKilometrageRefusee() {
        assertThrows(MetierException.class, () -> reservationMetier.reserver(
                1L, 1L, LocalDate.now().plusDays(1), LocalDate.now().plusDays(3), 0, null));
    }

    @Test
    void conflitDeDatesRefuse() {
        Reservation existante;
        Long clientLibre;
        try (Session s = ouvrir()) {
            existante = s.createQuery("select r from Reservation r join fetch r.vehicule "
                                    + "where r.statut = :st and r.dateDebut >= current_date order by r.dateDebut",
                            Reservation.class).setParameter("st", StatutReservation.CONFIRMEE)
                    .setMaxResults(1).getResultList().stream().findFirst().orElse(null);
            clientLibre = s.createQuery("select c.id from Client c where c.actif = true and not exists ("
                            + "select r from Reservation r where r.client = c and r.statut in (:st)) order by c.id", Long.class)
                    .setParameterList("st", List.of(StatutReservation.EN_ATTENTE, StatutReservation.CONFIRMEE))
                    .setMaxResults(1).getSingleResult();
        }
        assumeTrue(existante != null, "Aucune réservation confirmée à venir");
        MetierException e = assertThrows(MetierException.class, () -> reservationMetier.reserver(
                clientLibre, existante.getVehicule().getId(), existante.getDateDebut(), existante.getDateFin(),
                200, Collections.emptyList()));
        assertEquals("Ce véhicule est déjà réservé sur cette période.", e.getMessage());
        System.out.println("Conflit refusé : " + existante.getVehicule().getLibelle()
                + " du " + existante.getDateDebut() + " au " + existante.getDateFin());
    }

    @Test
    void limiteDeDeuxReservationsEnCours() {
        Long clientSature;
        try (Session s = ouvrir()) {
            clientSature = s.createQuery("select r.client.id from Reservation r where r.statut in (:st) "
                            + "group by r.client.id having count(r) >= 2 order by r.client.id", Long.class)
                    .setParameterList("st", List.of(StatutReservation.EN_ATTENTE, StatutReservation.CONFIRMEE))
                    .setMaxResults(1).getResultList().stream().findFirst().orElse(null);
        }
        assumeTrue(clientSature != null, "Aucun client avec 2 réservations en cours");
        MetierException e = assertThrows(MetierException.class, () -> reservationMetier.reserver(
                clientSature, 1L, LocalDate.now().plusDays(60), LocalDate.now().plusDays(62), 150, null));
        assertTrue(e.getMessage().startsWith("Vous avez déjà 2 réservations en cours"));
    }

    @Test
    void reservationDejaTraiteeNePeutPasEtreRevalidee() {
        Long idConfirmee;
        try (Session s = ouvrir()) {
            idConfirmee = s.createQuery("select r.id from Reservation r where r.statut = :st order by r.id", Long.class)
                    .setParameter("st", StatutReservation.CONFIRMEE).setMaxResults(1).getSingleResult();
        }
        Long agent = premierAgent();
        MetierException e = assertThrows(MetierException.class, () -> reservationMetier.valider(idConfirmee, agent));
        assertTrue(e.getMessage().startsWith("Cette réservation a déjà été traitée"));
        assertThrows(MetierException.class, () -> reservationMetier.refuser(idConfirmee, agent, "test"));
    }

    @Test
    void unClientNePeutPasValider() {
        Long idEnAttente;
        Long idClient;
        try (Session s = ouvrir()) {
            Reservation r = s.createQuery("select r from Reservation r join fetch r.client where r.statut = :st "
                            + "order by r.id", Reservation.class).setParameter("st", StatutReservation.EN_ATTENTE)
                    .setMaxResults(1).getSingleResult();
            idEnAttente = r.getId();
            idClient = r.getClient().getId();
        }
        assertThrows(MetierException.class, () -> reservationMetier.valider(idEnAttente, idClient));
    }

    @Test
    void departImpossibleSansValidation() {
        Long idEnAttente;
        try (Session s = ouvrir()) {
            idEnAttente = s.createQuery("select r.id from Reservation r where r.statut = :st order by r.id", Long.class)
                    .setParameter("st", StatutReservation.EN_ATTENTE).setMaxResults(1).getSingleResult();
        }
        MetierException e = assertThrows(MetierException.class,
                () -> locationMetier.demarrer(idEnAttente, premierAgent(), 10000, 100));
        assertTrue(e.getMessage().startsWith("Seule une réservation confirmée peut démarrer"));
    }

    // ================================================================ Véhicules et statistiques

    @Test
    void rechercheAvecPeriodeNeRenvoieQueDesVehiculesDisponibles() {
        CritereRecherche c = new CritereRecherche();
        c.setDateDebut(LocalDate.now().plusDays(1));
        c.setDateFin(LocalDate.now().plusDays(4));
        List<Vehicule> dispo = vehiculeMetier.rechercher(c);
        assertFalse(dispo.isEmpty());
        for (Vehicule v : dispo) {
            assertTrue(vehiculeMetier.estDisponible(v.getId(), c.getDateDebut(), c.getDateFin()));
        }
        System.out.println("Disponibles du " + c.getDateDebut() + " au " + c.getDateFin() + " : "
                + dispo.size() + " véhicule(s) sur 45");
    }

    @Test
    void tableauDeBord() {
        Map<String, Double> parMois = statistiquesMetier.revenuParMois(2025);
        assertEquals(12, parMois.size());
        Map<String, Long> parStatut = statistiquesMetier.vehiculesParStatut();
        assertEquals(45L, parStatut.values().stream().mapToLong(Long::longValue).sum());
        System.out.println("Véhicules par statut : " + parStatut);
    }

    // ================================================================ Scénario complet

    @Test
    void scenarioCompletInscriptionReservationValidationDepartRetourFacture() {
        LocalDate debut = LocalDate.now();
        LocalDate fin = debut.plusDays(3);

        // 1. Un nouveau client s'inscrit puis se connecte
        String email = PREFIXE_EMAIL + System.currentTimeMillis() + "@exemple.ma";
        Client client = authMetier.inscrireClient(nouveauClient(email, "TEST-" + System.currentTimeMillis()),
                "secret123");
        assertNotNull(client.getId());
        assertEquals(client.getId(), authMetier.authentifier(email, "secret123").getId());

        // 2. Il cherche un véhicule disponible aujourd'hui
        CritereRecherche c = new CritereRecherche();
        c.setDateDebut(debut);
        c.setDateFin(fin);
        Vehicule v = vehiculeMetier.rechercher(c).stream()
                .filter(x -> x.getStatut() == StatutVehicule.DISPONIBLE)
                .findFirst().orElse(null);
        assumeTrue(v != null, "Aucun véhicule disponible aujourd'hui");
        idVehiculeScenario = v.getId();
        kmInitialScenario = v.getKilometrage();
        statutInitialScenario = v.getStatut();

        // 3. Il réserve avec le GPS (équipement 1) et déclare 250 km
        Reservation r = reservationMetier.reserver(client.getId(), v.getId(), debut, fin, 250, List.of(1L));
        assertEquals(StatutReservation.EN_ATTENTE, r.getStatut());
        assertNull(r.getRisqueNonHonoree(), "Sans modèle IA actif, le risque est « indisponible »");

        // Une 2e réservation du même véhicule sur la même période est refusée
        assertThrows(MetierException.class,
                () -> reservationMetier.reserver(client.getId(), v.getId(), debut, fin, 100, null));

        // 4. Un agent valide
        Long agent = premierAgent();
        reservationMetier.valider(r.getId(), agent);
        assertThrows(MetierException.class, () -> reservationMetier.valider(r.getId(), agent));

        // 5. Départ du véhicule
        Location l = locationMetier.demarrer(r.getId(), agent, kmInitialScenario, 100);
        assertEquals(StatutLocation.EN_COURS, l.getStatut());
        assertEquals(fin, l.getDateRetourPrevue());
        assertEquals(StatutVehicule.LOUE, vehiculeMetier.trouver(v.getId()).getStatut());
        assertThrows(MetierException.class, () -> locationMetier.demarrer(r.getId(), agent, kmInitialScenario, 100));

        // 6. Retour (ici le jour même, donc sans retard) -> facture
        Facture f = locationMetier.enregistrerRetour(l.getId(), LocalDateTime.now(), kmInitialScenario + 240, 80);
        BigDecimal tarif = v.getTarifJournalier();
        assertEquals(Integer.valueOf(3), f.getNbJours());
        assertEquals(0, tarif.multiply(BigDecimal.valueOf(3)).compareTo(f.getMontantLocation()));
        assertEquals(0, new BigDecimal("90.00").compareTo(f.getMontantEquipements()));   // GPS 30 x 3
        assertEquals(Integer.valueOf(0), f.getJoursRetard());
        assertEquals(0, f.getMontantHt().add(f.getMontantTva()).compareTo(f.getMontantTtc()));
        assertEquals(StatutVehicule.DISPONIBLE, vehiculeMetier.trouver(v.getId()).getStatut());
        assertEquals(Integer.valueOf(kmInitialScenario + 240), vehiculeMetier.trouver(v.getId()).getKilometrage());
        assertThrows(MetierException.class,
                () -> locationMetier.enregistrerRetour(l.getId(), LocalDateTime.now(), kmInitialScenario + 300, 50));

        System.out.println("Scénario OK : " + v.getLibelle() + " | " + f.getNumero() + " | TTC " + f.getMontantTtc()
                + " MAD (nettoyé à la fin du test)");
    }

    private static Client nouveauClient(String email, String permis) {
        Client c = new Client();
        c.setNom("Test");
        c.setPrenom("Metier");
        c.setEmail(email);
        c.setTelephone("0600000000");
        c.setNumeroPermis(permis);
        c.setDateNaissance(LocalDate.of(1995, 5, 20));
        c.setDatePermis(LocalDate.of(2015, 6, 1));
        c.setAdresse("Rabat");
        return c;
    }
}
