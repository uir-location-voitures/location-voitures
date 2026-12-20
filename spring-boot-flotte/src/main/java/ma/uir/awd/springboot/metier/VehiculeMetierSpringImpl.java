package ma.uir.awd.springboot.metier;

import ma.uir.awd.metier.IVehiculeMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.StockagePhotos;
import ma.uir.awd.model.Categorie;
import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.Maintenance;
import ma.uir.awd.model.StatutLocation;
import ma.uir.awd.model.StatutReservation;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.model.Vehicule;
import ma.uir.awd.springboot.repository.CategorieRepository;
import ma.uir.awd.springboot.repository.LocationRepository;
import ma.uir.awd.springboot.repository.MaintenanceRepository;
import ma.uir.awd.springboot.repository.ReservationRepository;
import ma.uir.awd.springboot.repository.VehiculeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * MÊME interface métier que l'application Struts (ma.uir.awd.metier.IVehiculeMetier),
 * MÊMES règles que VehiculeMetierImpl, mais :
 *  - les DAO Hibernate sont remplacés par des repositories Spring Data JPA ;
 *  - les transactions sont gérées par Spring (@Transactional) au lieu de TransactionMetier.
 */
@Service
@Transactional
public class VehiculeMetierSpringImpl implements IVehiculeMetier {

    private static final Set<StatutReservation> STATUTS_OCCUPANTS =
            EnumSet.of(StatutReservation.EN_ATTENTE, StatutReservation.CONFIRMEE, StatutReservation.CONVERTIE);

    private final VehiculeRepository vehiculeRepository;
    private final CategorieRepository categorieRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final ReservationRepository reservationRepository;
    private final LocationRepository locationRepository;

    /** Injection par constructeur (Spring fournit les repositories). */
    public VehiculeMetierSpringImpl(VehiculeRepository vehiculeRepository,
                                    CategorieRepository categorieRepository,
                                    MaintenanceRepository maintenanceRepository,
                                    ReservationRepository reservationRepository,
                                    LocationRepository locationRepository) {
        this.vehiculeRepository = vehiculeRepository;
        this.categorieRepository = categorieRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.reservationRepository = reservationRepository;
        this.locationRepository = locationRepository;
    }

    @Override
    public Vehicule ajouter(Vehicule v) {
        verifierCaracteristiques(v);
        v.setCategorie(categorie(v.getCategorie().getId()));
        v.setImmatriculation(v.getImmatriculation().trim().toUpperCase());
        v.setStatut(StatutVehicule.DISPONIBLE);
        if (v.getKilometrage() == null) {
            v.setKilometrage(0);
        }
        if (v.getKilometrage() < 0) {
            throw new MetierException("Le kilométrage ne peut pas être négatif.");
        }
        return vehiculeRepository.save(v);
    }

    @Override
    public Vehicule modifier(Vehicule v) {
        if (v == null || v.getId() == null) {
            throw new MetierException("Véhicule à modifier introuvable.");
        }
        verifierCaracteristiques(v);
        Vehicule existant = trouver(v.getId());
        existant.setCategorie(categorie(v.getCategorie().getId()));
        existant.setMarque(v.getMarque().trim());
        existant.setModele(v.getModele().trim());
        existant.setImmatriculation(v.getImmatriculation().trim().toUpperCase());
        existant.setCarburant(v.getCarburant());
        existant.setBoiteVitesse(v.getBoiteVitesse());
        existant.setNbPlaces(v.getNbPlaces());
        existant.setTarifJournalier(v.getTarifJournalier());
        return existant;   // entité suivie : mise à jour au commit de la transaction Spring
    }

    @Override
    public void supprimer(Long idVehicule) {
        String motif = motifRefusSuppression(idVehicule);
        if (motif != null) {
            throw new MetierException(motif);
        }
        Vehicule v = trouver(idVehicule);
        String photo = v.getPhoto();
        vehiculeRepository.delete(v);       // maintenances supprimées en cascade
        StockagePhotos.supprimer(photo);
    }

    @Override
    public void supprimer(Long idVehicule, String immatriculationConfirmee) {
        Vehicule v = trouver(idVehicule);
        if (immatriculationConfirmee == null
                || !v.getImmatriculation().equalsIgnoreCase(immatriculationConfirmee.trim())) {
            throw new MetierException("Confirmation incorrecte : retapez exactement l'immatriculation "
                    + v.getImmatriculation() + ".");
        }
        supprimer(idVehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public String motifRefusSuppression(Long idVehicule) {
        Vehicule v = trouver(idVehicule);
        if (v.getStatut() == StatutVehicule.LOUE) {
            return "Impossible de supprimer un véhicule actuellement loué.";
        }
        long reservations = reservationRepository.countByVehiculeId(idVehicule);
        if (reservations > 0) {
            return "Ce véhicule a " + reservations + " réservation(s) dans l'historique : il ne peut pas "
                    + "être supprimé (les factures doivent être conservées). "
                    + "Mettez-le en maintenance pour le retirer de la location.";
        }
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public long nombreReservations(Long idVehicule) {
        return reservationRepository.countByVehiculeId(idVehicule);
    }

    @Override
    public Vehicule enregistrerPhoto(Long idVehicule, File fichier) {
        Vehicule v = vehiculeRepository.trouverPourMiseAJour(idVehicule)
                .orElseThrow(() -> new MetierException("Véhicule introuvable."));
        String ancien = v.getPhoto();
        v.setPhoto(StockagePhotos.enregistrer(idVehicule, fichier));
        StockagePhotos.supprimer(ancien);
        return v;
    }

    @Override
    @Transactional(readOnly = true)
    public File fichierPhoto(Long idVehicule) {
        return vehiculeRepository.findById(idVehicule)
                .map(v -> StockagePhotos.fichier(v.getPhoto()))
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public Vehicule trouver(Long idVehicule) {
        if (idVehicule == null) {
            throw new MetierException("Véhicule introuvable.");
        }
        return vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new MetierException("Véhicule introuvable."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> rechercher(CritereRecherche c) {
        List<Vehicule> candidats = c == null
                ? vehiculeRepository.rechercher(null, null, null, null, null)
                : vehiculeRepository.rechercher(c.getCategorieId(), c.getCarburant(), c.getBoite(),
                c.getPrixMin(), c.getPrixMax());
        if (c == null || !c.aUnePeriode()) {
            return candidats;
        }
        verifierPeriode(c.getDateDebut(), c.getDateFin());
        List<Vehicule> disponibles = new ArrayList<>();
        for (Vehicule v : candidats) {
            if (estDisponible(v.getId(), c.getDateDebut(), c.getDateFin())) {
                disponibles.add(v);
            }
        }
        return disponibles;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean estDisponible(Long idVehicule, LocalDate debut, LocalDate fin) {
        verifierPeriode(debut, fin);
        return reservationRepository.compterConflits(idVehicule, STATUTS_OCCUPANTS, debut, fin) == 0
                && maintenanceRepository.compterChevauchements(idVehicule, debut, fin) == 0
                && locationRepository.compterLocationsEnRetard(idVehicule, StatutLocation.EN_COURS) == 0;
    }

    @Override
    public Maintenance mettreEnMaintenance(Long idVehicule, Maintenance m) {
        if (m == null || m.getType() == null) {
            throw new MetierException("Le type de maintenance est obligatoire.");
        }
        LocalDate aujourdhui = LocalDate.now();
        if (m.getDateDebut() == null) {
            m.setDateDebut(aujourdhui);
        }
        if (m.getDateFin() != null && !m.getDateFin().isAfter(m.getDateDebut())) {
            throw new MetierException("La date de fin de maintenance doit être après la date de début.");
        }
        if (m.getCout() == null) {
            m.setCout(BigDecimal.ZERO);
        }
        if (m.getCout().signum() < 0) {
            throw new MetierException("Le coût ne peut pas être négatif.");
        }
        LocalDate finVerif = m.getDateFin() != null ? m.getDateFin() : m.getDateDebut().plusDays(1);
        Vehicule v = vehiculeRepository.trouverPourMiseAJour(idVehicule)
                .orElseThrow(() -> new MetierException("Véhicule introuvable."));
        boolean commenceAujourdhui = !m.getDateDebut().isAfter(aujourdhui);
        if (v.getStatut() == StatutVehicule.LOUE && commenceAujourdhui) {
            throw new MetierException("Le véhicule est actuellement loué : attendez son retour.");
        }
        if (maintenanceRepository.compterChevauchements(idVehicule, m.getDateDebut(), finVerif) > 0) {
            throw new MetierException("Une maintenance est déjà prévue sur cette période.");
        }
        if (reservationRepository.compterConflits(idVehicule, STATUTS_OCCUPANTS, m.getDateDebut(), finVerif) > 0) {
            throw new MetierException("Le véhicule est réservé sur cette période : "
                    + "traitez d'abord les réservations concernées.");
        }
        m.setVehicule(v);
        if (m.getKilometrage() == null) {
            m.setKilometrage(v.getKilometrage());
        }
        maintenanceRepository.save(m);
        if (commenceAujourdhui) {
            v.setStatut(StatutVehicule.EN_MAINTENANCE);
        }
        return m;
    }

    @Override
    public void terminerMaintenance(Long idMaintenance) {
        Maintenance m = maintenanceRepository.findById(idMaintenance == null ? -1L : idMaintenance)
                .orElseThrow(() -> new MetierException("Maintenance introuvable."));
        LocalDate aujourdhui = LocalDate.now();
        if (m.getDateFin() == null || m.getDateFin().isAfter(aujourdhui)) {
            m.setDateFin(aujourdhui.isAfter(m.getDateDebut()) ? aujourdhui : m.getDateDebut().plusDays(1));
        }
        Vehicule v = m.getVehicule();
        if (v.getStatut() == StatutVehicule.EN_MAINTENANCE) {
            v.setStatut(StatutVehicule.DISPONIBLE);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Maintenance> historiqueMaintenance(Long idVehicule) {
        return maintenanceRepository.findByVehiculeIdOrderByDateDebutDesc(idVehicule);
    }

    // ------------------------------------------------------------------ Règles communes

    private Categorie categorie(Long id) {
        return categorieRepository.findById(id == null ? -1L : id)
                .orElseThrow(() -> new MetierException("Catégorie introuvable."));
    }

    private void verifierCaracteristiques(Vehicule v) {
        if (v == null) {
            throw new MetierException("Informations du véhicule manquantes.");
        }
        if (v.getCategorie() == null || v.getCategorie().getId() == null) {
            throw new MetierException("La catégorie est obligatoire.");
        }
        if (estVide(v.getMarque()) || estVide(v.getModele()) || estVide(v.getImmatriculation())) {
            throw new MetierException("Marque, modèle et immatriculation sont obligatoires.");
        }
        if (v.getCarburant() == null || v.getBoiteVitesse() == null) {
            throw new MetierException("Le carburant et la boîte de vitesses sont obligatoires.");
        }
        if (v.getNbPlaces() == null || v.getNbPlaces() < 1 || v.getNbPlaces() > 9) {
            throw new MetierException("Le nombre de places doit être entre 1 et 9.");
        }
        if (v.getTarifJournalier() == null || v.getTarifJournalier().signum() <= 0) {
            throw new MetierException("Le tarif journalier doit être positif.");
        }
    }

    private static void verifierPeriode(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) {
            throw new MetierException("Les dates de début et de fin sont obligatoires.");
        }
        if (!fin.isAfter(debut)) {
            throw new MetierException("La date de fin doit être après la date de début.");
        }
    }

    private static boolean estVide(String s) {
        return s == null || s.isBlank();
    }
}
