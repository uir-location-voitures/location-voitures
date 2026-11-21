package ma.uir.awd.metier;

import ma.uir.awd.dao.EquipementDaoImpl;
import ma.uir.awd.dao.IEquipementDao;
import ma.uir.awd.dao.ILocationDao;
import ma.uir.awd.dao.IMaintenanceDao;
import ma.uir.awd.dao.IParametresDao;
import ma.uir.awd.dao.IReservationDao;
import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.dao.IVehiculeDao;
import ma.uir.awd.dao.LocationDaoImpl;
import ma.uir.awd.dao.MaintenanceDaoImpl;
import ma.uir.awd.dao.ParametresDaoImpl;
import ma.uir.awd.dao.ReservationDaoImpl;
import ma.uir.awd.dao.UtilisateurDaoImpl;
import ma.uir.awd.dao.VehiculeDaoImpl;
import ma.uir.awd.metier.ml.FiabiliteMetierImpl;
import ma.uir.awd.metier.ml.IFiabiliteMetier;
import ma.uir.awd.metier.ml.ScoreFiabilite;
import ma.uir.awd.model.Agent;
import ma.uir.awd.model.Client;
import ma.uir.awd.model.Equipement;
import ma.uir.awd.model.Parametres;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.StatutReservation;
import ma.uir.awd.model.Utilisateur;
import ma.uir.awd.model.Vehicule;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

public class ReservationMetierImpl implements IReservationMetier {

    /** Durée maximale d'une réservation, en jours. */
    static final int DUREE_MAXIMALE = 30;
    /** On ne peut pas réserver plus de 6 mois à l'avance. */
    static final int RESERVATION_MAX_MOIS_AVANCE = 6;

    private final IReservationDao reservationDao;
    private final ILocationDao locationDao;
    private final IVehiculeDao vehiculeDao;
    private final IMaintenanceDao maintenanceDao;
    private final IEquipementDao equipementDao;
    private final IParametresDao parametresDao;
    private final IUtilisateurDao utilisateurDao;
    private final IFiabiliteMetier fiabiliteMetier;

    public ReservationMetierImpl() {
        this(new ReservationDaoImpl(), new LocationDaoImpl(), new VehiculeDaoImpl(), new MaintenanceDaoImpl(),
                new EquipementDaoImpl(), new ParametresDaoImpl(), new UtilisateurDaoImpl(),
                new FiabiliteMetierImpl());
    }

    public ReservationMetierImpl(IReservationDao reservationDao, ILocationDao locationDao,
                                 IVehiculeDao vehiculeDao, IMaintenanceDao maintenanceDao,
                                 IEquipementDao equipementDao, IParametresDao parametresDao,
                                 IUtilisateurDao utilisateurDao, IFiabiliteMetier fiabiliteMetier) {
        this.reservationDao = reservationDao;
        this.locationDao = locationDao;
        this.vehiculeDao = vehiculeDao;
        this.maintenanceDao = maintenanceDao;
        this.equipementDao = equipementDao;
        this.parametresDao = parametresDao;
        this.utilisateurDao = utilisateurDao;
        this.fiabiliteMetier = fiabiliteMetier;
    }

    // ------------------------------------------------------------------ Client

    @Override
    public Reservation reserver(Long idClient, Long idVehicule, LocalDate debut, LocalDate fin,
                                Integer kmEstime, List<Long> idsEquipements) {
        verifierPeriode(debut, fin);
        if (kmEstime == null || kmEstime <= 0) {
            throw new MetierException("Indiquez une estimation du kilométrage (nombre positif).");
        }
        List<Long> ids = idsEquipements == null ? Collections.emptyList() : idsEquipements;

        return TransactionMetier.executer(() -> {
            Client client = chargerClient(idClient);
            verifierLimiteClient(idClient);

            // Verrou : deux clients qui réservent le même véhicule passent l'un après l'autre
            Vehicule v = vehiculeDao.findByIdPourMiseAJour(idVehicule);
            if (v == null) {
                throw new MetierException("Véhicule introuvable.");
            }
            if (reservationDao.existeConflit(idVehicule, debut, fin)) {
                throw new MetierException("Ce véhicule est déjà réservé sur cette période.");
            }
            if (maintenanceDao.existeChevauchement(idVehicule, debut, fin)) {
                throw new MetierException("Ce véhicule est en maintenance sur cette période.");
            }
            if (locationDao.existeLocationEnRetard(idVehicule)) {
                throw new MetierException("Ce véhicule n'a pas encore été rendu : "
                        + "il ne peut pas être réservé pour le moment.");
            }

            Reservation r = new Reservation();
            r.setClient(client);
            r.setVehicule(v);
            r.setDateCreation(LocalDateTime.now());
            r.setDateDebut(debut);
            r.setDateFin(fin);
            r.setKmEstime(kmEstime);
            r.setStatut(StatutReservation.EN_ATTENTE);
            r.setEquipements(new HashSet<>(chargerEquipements(ids)));
            reservationDao.save(r);

            r.setRisqueNonHonoree(evaluerRisque(r));
            return r;
        });
    }

    @Override
    public BigDecimal estimerPrix(Long idVehicule, LocalDate debut, LocalDate fin, List<Long> idsEquipements) {
        verifierPeriode(debut, fin);
        Vehicule v = vehiculeDao.findById(idVehicule);
        if (v == null) {
            throw new MetierException("Véhicule introuvable.");
        }
        Parametres p = parametres();
        BigDecimal jours = BigDecimal.valueOf(fin.toEpochDay() - debut.toEpochDay());
        BigDecimal parJour = v.getTarifJournalier();
        for (Equipement e : chargerEquipements(idsEquipements == null ? Collections.emptyList() : idsEquipements)) {
            parJour = parJour.add(e.getPrixJournalier());
        }
        BigDecimal ht = parJour.multiply(jours);
        return ht.add(ht.multiply(p.getTauxTva())).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public void annuler(Long idReservation, Long idClient) {
        TransactionMetier.executer(() -> {
            Reservation r = chargerPourMiseAJour(idReservation);
            if (r.getClient() == null || !r.getClient().getId().equals(idClient)) {
                throw new MetierException("Vous ne pouvez annuler que vos propres réservations.");
            }
            if (r.getStatut() != StatutReservation.EN_ATTENTE && r.getStatut() != StatutReservation.CONFIRMEE) {
                throw new MetierException("Cette réservation ne peut plus être annulée (statut "
                        + r.getStatut() + ").");
            }
            r.annuler();
        });
    }

    @Override
    public List<Reservation> mesReservations(Long idClient) {
        return reservationDao.findByClient(idClient);
    }

    // ------------------------------------------------------------------ Agent

    @Override
    public List<Reservation> reservationsConfirmees() {
        return reservationDao.findConfirmees();
    }

    @Override
    public List<Reservation> reservationsEnAttente() {
        return reservationDao.findEnAttente();
    }

    @Override
    public void valider(Long idReservation, Long idAgent) {
        TransactionMetier.executer(() -> {
            Agent agent = chargerAgent(idAgent);
            Reservation r = chargerPourMiseAJour(idReservation);
            verifierTraitable(r);
            if (r.getDateDebut().isBefore(LocalDate.now())) {
                throw new MetierException("La date de début est dépassée : refusez cette réservation.");
            }
            r.valider(agent);
        });
    }

    @Override
    public void refuser(Long idReservation, Long idAgent, String motif) {
        if (motif == null || motif.isBlank()) {
            throw new MetierException("Indiquez le motif du refus.");
        }
        TransactionMetier.executer(() -> {
            Agent agent = chargerAgent(idAgent);
            Reservation r = chargerPourMiseAJour(idReservation);
            verifierTraitable(r);
            r.refuser(agent, motif.trim());
        });
    }

    // ------------------------------------------------------------------ Règles

    private void verifierPeriode(LocalDate debut, LocalDate fin) {
        VehiculeMetierImpl.verifierPeriode(debut, fin);
        LocalDate aujourdhui = LocalDate.now();
        if (debut.isBefore(aujourdhui)) {
            throw new MetierException("La date de début ne peut pas être dans le passé.");
        }
        if (debut.isAfter(aujourdhui.plusMonths(RESERVATION_MAX_MOIS_AVANCE))) {
            throw new MetierException("On ne peut pas réserver plus de "
                    + RESERVATION_MAX_MOIS_AVANCE + " mois à l'avance.");
        }
        if (fin.toEpochDay() - debut.toEpochDay() > DUREE_MAXIMALE) {
            throw new MetierException("Une réservation ne peut pas dépasser " + DUREE_MAXIMALE + " jours.");
        }
    }

    /** Limite anti-abus (ex. un client qui réserve toutes les voitures). */
    private void verifierLimiteClient(Long idClient) {
        int max = parametres().getMaxReservationsEnCours();
        if (reservationDao.compterEnCoursParClient(idClient) >= max) {
            throw new MetierException("Vous avez déjà " + max + " réservations en cours : "
                    + "attendez qu'elles soient traitées ou annulez-en une.");
        }
    }

    /** Une réservation ne se traite qu'une fois (appelée après le verrou FOR UPDATE). */
    private void verifierTraitable(Reservation r) {
        if (r.getStatut() != StatutReservation.EN_ATTENTE) {
            throw new MetierException("Cette réservation a déjà été traitée (statut " + r.getStatut() + ").");
        }
    }

    private Double evaluerRisque(Reservation r) {
        if (fiabiliteMetier == null) {
            return null;
        }
        try {
            ScoreFiabilite score = fiabiliteMetier.evaluer(r);
            return score == null ? null : score.getProbabiliteNonHonoree();
        } catch (RuntimeException e) {
            // Une prédiction indisponible ne doit jamais bloquer la réservation
            return null;
        }
    }

    private Client chargerClient(Long idClient) {
        Utilisateur u = idClient == null ? null : utilisateurDao.findById(idClient);
        if (!(u instanceof Client)) {
            throw new MetierException("Seul un client peut réserver.");
        }
        if (!Boolean.TRUE.equals(u.getActif())) {
            throw new MetierException("Ce compte est désactivé.");
        }
        return (Client) u;
    }

    private Agent chargerAgent(Long idAgent) {
        Utilisateur u = idAgent == null ? null : utilisateurDao.findById(idAgent);
        if (!(u instanceof Agent)) {
            throw new MetierException("Seul un agent peut traiter une réservation.");
        }
        return (Agent) u;
    }

    private Reservation chargerPourMiseAJour(Long idReservation) {
        Reservation r = idReservation == null ? null : reservationDao.findByIdPourMiseAJour(idReservation);
        if (r == null) {
            throw new MetierException("Réservation introuvable.");
        }
        return r;
    }

    private List<Equipement> chargerEquipements(List<Long> ids) {
        if (ids.isEmpty()) {
            return Collections.emptyList();
        }
        List<Equipement> equipements = equipementDao.findByIds(ids);
        if (equipements.size() != new HashSet<>(ids).size()) {
            throw new MetierException("Un des équipements choisis n'existe pas.");
        }
        for (Equipement e : equipements) {
            if (!Boolean.TRUE.equals(e.getActif())) {
                throw new MetierException("L'équipement « " + e.getLibelle() + " » n'est plus proposé.");
            }
        }
        return equipements;
    }

    private Parametres parametres() {
        Parametres p = parametresDao.get();
        if (p == null) {
            throw new MetierException("Paramètres de l'agence introuvables.");
        }
        return p;
    }
}
