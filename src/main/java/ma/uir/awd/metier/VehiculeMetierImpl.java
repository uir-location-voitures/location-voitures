package ma.uir.awd.metier;

import ma.uir.awd.dao.ILocationDao;
import ma.uir.awd.dao.IMaintenanceDao;
import ma.uir.awd.dao.IReservationDao;
import ma.uir.awd.dao.IVehiculeDao;
import ma.uir.awd.dao.LocationDaoImpl;
import ma.uir.awd.dao.MaintenanceDaoImpl;
import ma.uir.awd.dao.ReservationDaoImpl;
import ma.uir.awd.dao.VehiculeDaoImpl;
import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.Maintenance;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.model.Vehicule;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VehiculeMetierImpl implements IVehiculeMetier {

    private static final Logger LOG = LogManager.getLogger(VehiculeMetierImpl.class);

    private final IVehiculeDao vehiculeDao;
    private final IMaintenanceDao maintenanceDao;
    private final IReservationDao reservationDao;
    private final ILocationDao locationDao;

    public VehiculeMetierImpl() {
        this(new VehiculeDaoImpl(), new MaintenanceDaoImpl(), new ReservationDaoImpl(), new LocationDaoImpl());
    }

    public VehiculeMetierImpl(IVehiculeDao vehiculeDao, IMaintenanceDao maintenanceDao,
                              IReservationDao reservationDao, ILocationDao locationDao) {
        this.vehiculeDao = vehiculeDao;
        this.maintenanceDao = maintenanceDao;
        this.reservationDao = reservationDao;
        this.locationDao = locationDao;
    }

    @Override
    public Vehicule ajouter(Vehicule v) {
        verifierCaracteristiques(v);
        v.setImmatriculation(v.getImmatriculation().trim().toUpperCase());
        v.setStatut(StatutVehicule.DISPONIBLE);
        if (v.getKilometrage() == null) {
            v.setKilometrage(0);
        }
        if (v.getKilometrage() < 0) {
            throw new MetierException("Le kilométrage ne peut pas être négatif.");
        }
        return TransactionMetier.executer(() -> vehiculeDao.save(v));
    }

    @Override
    public Vehicule modifier(Vehicule v) {
        if (v == null || v.getId() == null) {
            throw new MetierException("Véhicule à modifier introuvable.");
        }
        verifierCaracteristiques(v);
        return TransactionMetier.executer(() -> {
            Vehicule existant = chargerOuErreur(v.getId());
            existant.setCategorie(v.getCategorie());
            existant.setMarque(v.getMarque().trim());
            existant.setModele(v.getModele().trim());
            existant.setImmatriculation(v.getImmatriculation().trim().toUpperCase());
            existant.setCarburant(v.getCarburant());
            existant.setBoiteVitesse(v.getBoiteVitesse());
            existant.setNbPlaces(v.getNbPlaces());
            existant.setTarifJournalier(v.getTarifJournalier());
            // La photo est gérée par enregistrerPhoto() : on ne l'efface pas ici.
            return existant;
        });
    }

    @Override
    public void supprimer(Long idVehicule) {
        String motif = motifRefusSuppression(idVehicule);
        if (motif != null) {
            throw new MetierException(motif);
        }
        String photo = trouver(idVehicule).getPhoto();
        // Les maintenances du véhicule sont supprimées avec lui (composition, cascade)
        TransactionMetier.executer(() -> vehiculeDao.delete(idVehicule));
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
        LOG.info("Véhicule supprimé : {} (id {})", v.getLibelle(), idVehicule);
    }

    @Override
    public String motifRefusSuppression(Long idVehicule) {
        Vehicule v = trouver(idVehicule);
        if (v.getStatut() == StatutVehicule.LOUE) {
            return "Impossible de supprimer un véhicule actuellement loué.";
        }
        long reservations = reservationDao.compterParVehicule(idVehicule);
        if (reservations > 0) {
            return "Ce véhicule a " + reservations + " réservation(s) dans l'historique : il ne peut pas "
                    + "être supprimé (les factures doivent être conservées). "
                    + "Mettez-le en maintenance pour le retirer de la location.";
        }
        return null;
    }

    @Override
    public long nombreReservations(Long idVehicule) {
        return reservationDao.compterParVehicule(idVehicule);
    }

    @Override
    public Vehicule enregistrerPhoto(Long idVehicule, File fichier) {
        trouver(idVehicule);
        String nouveau = StockagePhotos.enregistrer(idVehicule, fichier);
        String[] ancien = new String[1];
        Vehicule v;
        try {
            v = TransactionMetier.executer(() -> {
                Vehicule existant = vehiculeDao.findByIdPourMiseAJour(idVehicule);
                ancien[0] = existant.getPhoto();
                existant.setPhoto(nouveau);
                return existant;
            });
        } catch (RuntimeException e) {
            StockagePhotos.supprimer(nouveau);
            throw e;
        }
        StockagePhotos.supprimer(ancien[0]);
        return v;
    }

    @Override
    public File fichierPhoto(Long idVehicule) {
        Vehicule v = idVehicule == null ? null : vehiculeDao.findById(idVehicule);
        return v == null ? null : StockagePhotos.fichier(v.getPhoto());
    }

    @Override
    public Vehicule trouver(Long idVehicule) {
        Vehicule v = idVehicule == null ? null : vehiculeDao.findById(idVehicule);
        if (v == null) {
            throw new MetierException("Véhicule introuvable.");
        }
        return v;
    }

    @Override
    public List<Vehicule> rechercher(CritereRecherche criteres) {
        List<Vehicule> candidats = vehiculeDao.rechercher(criteres);
        if (criteres == null || !criteres.aUnePeriode()) {
            return candidats;
        }
        verifierPeriode(criteres.getDateDebut(), criteres.getDateFin());
        List<Vehicule> disponibles = new ArrayList<>();
        for (Vehicule v : candidats) {
            if (estDisponible(v.getId(), criteres.getDateDebut(), criteres.getDateFin())) {
                disponibles.add(v);
            }
        }
        return disponibles;
    }

    @Override
    public boolean estDisponible(Long idVehicule, LocalDate debut, LocalDate fin) {
        verifierPeriode(debut, fin);
        return !reservationDao.existeConflit(idVehicule, debut, fin)
                && !maintenanceDao.existeChevauchement(idVehicule, debut, fin)
                && !locationDao.existeLocationEnRetard(idVehicule);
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
        // Maintenance sans date de fin : on vérifie au moins le premier jour
        LocalDate finVerif = m.getDateFin() != null ? m.getDateFin() : m.getDateDebut().plusDays(1);

        return TransactionMetier.executer(() -> {
            Vehicule v = vehiculeDao.findByIdPourMiseAJour(idVehicule);
            if (v == null) {
                throw new MetierException("Véhicule introuvable.");
            }
            boolean commenceAujourdhui = !m.getDateDebut().isAfter(aujourdhui);
            if (v.getStatut() == StatutVehicule.LOUE && commenceAujourdhui) {
                throw new MetierException("Le véhicule est actuellement loué : attendez son retour.");
            }
            if (maintenanceDao.existeChevauchement(idVehicule, m.getDateDebut(), finVerif)) {
                throw new MetierException("Une maintenance est déjà prévue sur cette période.");
            }
            if (reservationDao.existeConflit(idVehicule, m.getDateDebut(), finVerif)) {
                throw new MetierException("Le véhicule est réservé sur cette période : "
                        + "traitez d'abord les réservations concernées.");
            }
            m.setVehicule(v);
            if (m.getKilometrage() == null) {
                m.setKilometrage(v.getKilometrage());
            }
            maintenanceDao.save(m);
            if (commenceAujourdhui) {
                v.setStatut(StatutVehicule.EN_MAINTENANCE);
            }
            return m;
        });
    }

    @Override
    public void terminerMaintenance(Long idMaintenance) {
        TransactionMetier.executer(() -> {
            Maintenance m = idMaintenance == null ? null : maintenanceDao.findById(idMaintenance);
            if (m == null) {
                throw new MetierException("Maintenance introuvable.");
            }
            LocalDate aujourdhui = LocalDate.now();
            if (m.getDateFin() == null || m.getDateFin().isAfter(aujourdhui)) {
                // Contrainte SQL : date_fin > date_debut
                LocalDate fin = aujourdhui.isAfter(m.getDateDebut()) ? aujourdhui : m.getDateDebut().plusDays(1);
                m.setDateFin(fin);
            }
            Vehicule v = vehiculeDao.findByIdPourMiseAJour(m.getVehicule().getId());
            if (v.getStatut() == StatutVehicule.EN_MAINTENANCE) {
                v.setStatut(StatutVehicule.DISPONIBLE);
            }
        });
    }

    @Override
    public List<Maintenance> historiqueMaintenance(Long idVehicule) {
        return maintenanceDao.findByVehicule(idVehicule);
    }

    private Vehicule chargerOuErreur(Long id) {
        Vehicule v = vehiculeDao.findById(id);
        if (v == null) {
            throw new MetierException("Véhicule introuvable.");
        }
        return v;
    }

    private void verifierCaracteristiques(Vehicule v) {
        if (v == null) {
            throw new MetierException("Informations du véhicule manquantes.");
        }
        if (v.getCategorie() == null) {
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

    static void verifierPeriode(LocalDate debut, LocalDate fin) {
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
