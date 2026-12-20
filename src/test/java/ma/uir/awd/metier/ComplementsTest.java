package ma.uir.awd.metier;

import ma.uir.awd.dao.HibernateUtil;
import ma.uir.awd.model.Agent;
import ma.uir.awd.model.Categorie;
import ma.uir.awd.model.Facture;
import ma.uir.awd.model.TypeBoite;
import ma.uir.awd.model.TypeCarburant;
import ma.uir.awd.model.Vehicule;
import org.hibernate.Session;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Tests des fonctions ajoutées pour couvrir tout le cahier des charges :
 * photo du véhicule, suppression sécurisée, CRUD des catégories et des utilisateurs,
 * historique de l'agent, factures du client, liste de toutes les locations.
 * Tout ce qui est créé ici est supprimé à la fin (préfixes TEST-CPL / test.complements.).
 */
@org.junit.jupiter.api.condition.EnabledIfSystemProperty(named = "db.url",
        matches = "\\Qjdbc:mysql://127.0.0.1:3307/awd_isole_01a29434?useSSL=false&serverTimezone=Africa/Casablanca&allowPublicKeyRetrieval=true\\E")
class ComplementsTest {

    private static final String URL = System.getProperty("db.url");
    private static Path dossierPhotos;

    private final IVehiculeMetier vehiculeMetier = new VehiculeMetierImpl();
    private final IAdministrationMetier administrationMetier = new AdministrationMetierImpl();
    private final IUtilisateurMetier utilisateurMetier = new UtilisateurMetierImpl();
    private final ILocationMetier locationMetier = new LocationMetierImpl();
    private final IFactureMetier factureMetier = new FactureMetierImpl();

    @BeforeAll
    static void preparer() throws Exception {
        boolean ok;
        try (Connection c = DriverManager.getConnection(URL, "root", "")) {
            if (!"awd_isole_01a29434".equals(c.getCatalog())) throw new AssertionError("Base non isolée");
            ok = c.isValid(2);
        } catch (Exception e) {
            ok = false;
        }
        assumeTrue(ok, "Base isolée non joignable : test ignoré");
        System.setProperty("db.url", URL);
        // Les photos des tests vont dans un dossier temporaire, pas dans le vrai dossier
        dossierPhotos = Files.createTempDirectory("photos-test");
        System.setProperty("photos.dir", dossierPhotos.toString());
        nettoyer();
    }

    @AfterAll
    static void fin() {
        nettoyer();
        System.clearProperty("photos.dir");
    }

    private static void nettoyer() {
        try (Connection c = DriverManager.getConnection(URL, "root", "")) {
            if (!"awd_isole_01a29434".equals(c.getCatalog())) throw new AssertionError("Base non isolée");
            c.createStatement().executeUpdate("DELETE FROM maintenance WHERE vehicule_id IN "
                    + "(SELECT id FROM vehicule WHERE immatriculation LIKE 'TEST-CPL%')");
            c.createStatement().executeUpdate("DELETE FROM vehicule WHERE immatriculation LIKE 'TEST-CPL%'");
            c.createStatement().executeUpdate("DELETE FROM categorie WHERE libelle LIKE 'Test complément%'");
            String comptes = "(SELECT id FROM utilisateur WHERE email LIKE 'test.complements.%')";
            c.createStatement().executeUpdate("DELETE FROM agent WHERE id IN " + comptes);
            c.createStatement().executeUpdate("DELETE FROM utilisateur WHERE email LIKE 'test.complements.%'");
        } catch (Exception e) {
            throw new IllegalStateException("Nettoyage impossible : " + e.getMessage(), e);
        }
    }

    private Vehicule nouveauVehicule(String immatriculation) {
        Categorie cat = administrationMetier.categories().get(0);
        Vehicule v = new Vehicule();
        v.setCategorie(cat);
        v.setMarque("Renault");
        v.setModele("Test");
        v.setImmatriculation(immatriculation);
        v.setCarburant(TypeCarburant.DIESEL);
        v.setBoiteVitesse(TypeBoite.MANUELLE);
        v.setNbPlaces(5);
        v.setTarifJournalier(new BigDecimal("250.00"));
        v.setKilometrage(1000);
        return vehiculeMetier.ajouter(v);
    }

    private Long idVehiculeAvecHistorique() {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery("select r.vehicule.id from Reservation r order by r.id", Long.class)
                    .setMaxResults(1).getSingleResult();
        }
    }

    // ================================================================ 1. Photo

    @Test
    void photoValideEnregistreeEtFichierInvalideRefuse() throws Exception {
        Vehicule v = nouveauVehicule("TEST-CPL-01");
        // Un vrai PNG minimal (signature 89 50 4E 47)
        File png = File.createTempFile("photo", ".png");
        Files.write(png.toPath(), new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0});
        vehiculeMetier.enregistrerPhoto(v.getId(), png);
        File stockee = vehiculeMetier.fichierPhoto(v.getId());
        assertNotNull(stockee, "la photo doit être retrouvée");
        assertTrue(stockee.getName().startsWith("vehicule-" + v.getId() + "-"));
        System.out.println("Photo enregistrée : " + stockee);

        // Un fichier texte renommé en .jpg est refusé (on lit la signature, pas le nom)
        File faux = File.createTempFile("faux", ".jpg");
        Files.writeString(faux.toPath(), "ceci n'est pas une image");
        MetierException e = assertThrows(MetierException.class, () -> vehiculeMetier.enregistrerPhoto(v.getId(), faux));
        System.out.println("Refus attendu : " + e.getMessage());
    }

    @Test
    void nomDePhotoDangereuxIgnore() {
        assertNull(StockagePhotos.fichier("../../etc/passwd"));
        assertNull(StockagePhotos.fichier("vehicule-1-1.exe"));
    }

    // ================================================================ 2. Suppression sécurisée

    @Test
    void suppressionSecuriseeDunVehiculeSansHistorique() {
        Vehicule v = nouveauVehicule("TEST-CPL-02");
        assertNull(vehiculeMetier.motifRefusSuppression(v.getId()));
        MetierException e = assertThrows(MetierException.class,
                () -> vehiculeMetier.supprimer(v.getId(), "MAUVAISE-IMMAT"));
        System.out.println("Refus attendu : " + e.getMessage());
        vehiculeMetier.supprimer(v.getId(), "test-cpl-02");   // casse ignorée
        assertThrows(MetierException.class, () -> vehiculeMetier.trouver(v.getId()));
    }

    @Test
    void suppressionRefuseePourVehiculeAvecHistorique() {
        Long id = idVehiculeAvecHistorique();
        String motif = vehiculeMetier.motifRefusSuppression(id);
        assertNotNull(motif);
        System.out.println("Refus attendu : " + motif);
        String immat = vehiculeMetier.trouver(id).getImmatriculation();
        assertThrows(MetierException.class, () -> vehiculeMetier.supprimer(id, immat));
        assertNotNull(vehiculeMetier.trouver(id), "le véhicule doit toujours exister");
    }

    // ================================================================ 5. CRUD catégories

    @Test
    void categorieCreeeModifieeSupprimee() {
        Categorie c = administrationMetier.ajouterCategorie("Test complément A", "créée par le test");
        administrationMetier.modifierCategorie(c.getId(), "Test complément B", "modifiée");
        assertTrue(administrationMetier.categories().stream()
                .anyMatch(x -> x.getLibelle().equals("Test complément B")));
        administrationMetier.supprimerCategorie(c.getId());
        assertTrue(administrationMetier.categories().stream().noneMatch(x -> x.getId().equals(c.getId())));
    }

    @Test
    void categorieAvecVehiculesNonSupprimable() {
        Categorie premiere = administrationMetier.categories().get(0);
        MetierException e = assertThrows(MetierException.class,
                () -> administrationMetier.supprimerCategorie(premiere.getId()));
        System.out.println("Refus attendu : " + e.getMessage());
    }

    // ================================================================ 5. CRUD utilisateurs

    @Test
    void agentCreeModifieSupprime() {
        Agent a = new Agent();
        a.setNom("Complement");
        a.setPrenom("Test");
        a.setEmail("test.complements.agent@exemple.ma");
        a.setMatricule("TST-CPL1");
        Agent cree = (Agent) utilisateurMetier.creer(a, "agent123");

        Agent modif = new Agent();
        modif.setId(cree.getId());
        modif.setNom("Complement");
        modif.setPrenom("Modifié");
        modif.setEmail("test.complements.agent@exemple.ma");
        modif.setMatricule("tst-cpl2");
        modif.setActif(Boolean.TRUE);
        utilisateurMetier.modifier(modif);
        Agent relu = (Agent) utilisateurMetier.trouver(cree.getId());
        assertEquals("Modifié", relu.getPrenom());
        assertEquals("TST-CPL2", relu.getMatricule());

        assertEquals(0, utilisateurMetier.historique(cree.getId()));
        utilisateurMetier.supprimerDefinitivement(cree.getId(), -1L);
        assertThrows(MetierException.class, () -> utilisateurMetier.trouver(cree.getId()));
    }

    @Test
    void compteAvecHistoriqueOuSoiMemeNonSupprimable() {
        Long agent;
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            agent = s.createQuery("select l.agent.id from Location l order by l.id", Long.class)
                    .setMaxResults(1).getSingleResult();
        }
        assertTrue(utilisateurMetier.historique(agent) > 0);
        MetierException e = assertThrows(MetierException.class,
                () -> utilisateurMetier.supprimerDefinitivement(agent, -1L));
        System.out.println("Refus attendu : " + e.getMessage());
        assertThrows(MetierException.class, () -> utilisateurMetier.supprimerDefinitivement(agent, agent));
    }

    // ================================================================ 3, 4, 6. Historiques et factures

    @Test
    void historiqueAgentAvecFactures() {
        Long agent;
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            agent = s.createQuery("select l.agent.id from Location l order by l.id", Long.class)
                    .setMaxResults(1).getSingleResult();
        }
        List<LigneLocation> lignes = locationMetier.historiqueAgentAvecFactures(agent);
        assertTrue(lignes.size() > 0);
        assertTrue(lignes.stream().allMatch(l -> l.getLocation().getAgent().getId().equals(agent)));
        long facturees = lignes.stream().filter(l -> l.getFacture() != null).count();
        // Les associations sont chargées : utilisables dans la JSP après fermeture de la session
        String client = lignes.get(0).getLocation().getReservation().getClient().getNomComplet();
        System.out.println("Agent " + agent + " : " + lignes.size() + " location(s), " + facturees
                + " facturée(s) ; dernière pour " + client);
    }

    @Test
    void factureVisibleSeulementParSonClient() {
        Long idFacture;
        Long idClient;
        Long autreClient;
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            Object[] ligne = s.createQuery("select f.id, f.location.reservation.client.id from Facture f order by f.id",
                    Object[].class).setMaxResults(1).getSingleResult();
            idFacture = (Long) ligne[0];
            idClient = (Long) ligne[1];
            autreClient = s.createQuery("select c.id from Client c where c.id <> :id order by c.id", Long.class)
                    .setParameter("id", idClient).setMaxResults(1).getSingleResult();
        }
        Facture f = factureMetier.factureDuClient(idFacture, idClient);
        assertEquals(idFacture, f.getId());
        assertTrue(factureMetier.facturesClient(idClient).stream().anyMatch(x -> x.getId().equals(idFacture)));
        MetierException e = assertThrows(MetierException.class,
                () -> factureMetier.factureDuClient(idFacture, autreClient));
        System.out.println("Refus attendu : " + e.getMessage());
    }

    @Test
    void toutesLesLocationsPourAdministrateur() {
        List<LigneLocation> toutes = locationMetier.toutesLesLocations(null, 50);
        assertEquals(50, toutes.size());
        List<LigneLocation> enCours = locationMetier.toutesLesLocations(ma.uir.awd.model.StatutLocation.EN_COURS, 300);
        assertTrue(enCours.stream().allMatch(l -> l.getFacture() == null));
        System.out.println("Locations en cours : " + enCours.size());
    }
}
