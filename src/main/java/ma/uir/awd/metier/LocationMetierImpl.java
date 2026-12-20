package ma.uir.awd.metier;

import ma.uir.awd.dao.FactureDaoImpl;
import ma.uir.awd.dao.IFactureDao;
import ma.uir.awd.dao.ILocationDao;
import ma.uir.awd.dao.IParametresDao;
import ma.uir.awd.dao.IReservationDao;
import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.dao.IVehiculeDao;
import ma.uir.awd.dao.LocationDaoImpl;
import ma.uir.awd.dao.ParametresDaoImpl;
import ma.uir.awd.dao.ReservationDaoImpl;
import ma.uir.awd.dao.UtilisateurDaoImpl;
import ma.uir.awd.dao.VehiculeDaoImpl;
import ma.uir.awd.metier.ml.IRisqueRetardMetier;
import ma.uir.awd.metier.ml.PredictionRetard;
import ma.uir.awd.metier.ml.RisqueRetardMetierImpl;
import ma.uir.awd.model.Agent;
import ma.uir.awd.model.Facture;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Parametres;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.StatutLocation;
import ma.uir.awd.model.StatutReservation;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.model.Utilisateur;
import ma.uir.awd.model.Vehicule;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class LocationMetierImpl implements ILocationMetier {

    private final ILocationDao locationDao;
    private final IReservationDao reservationDao;
    private final IVehiculeDao vehiculeDao;
    private final IFactureDao factureDao;
    private final IParametresDao parametresDao;
    private final IUtilisateurDao utilisateurDao;
    private final IFacturationMetier facturationMetier;
    private final IRisqueRetardMetier risqueRetardMetier;

    public LocationMetierImpl() {
        this(new LocationDaoImpl(), new ReservationDaoImpl(), new VehiculeDaoImpl(), new FactureDaoImpl(),
                new ParametresDaoImpl(), new UtilisateurDaoImpl(), new FacturationMetierImpl(),
                new RisqueRetardMetierImpl());
    }

    public LocationMetierImpl(ILocationDao locationDao, IReservationDao reservationDao, IVehiculeDao vehiculeDao,
                              IFactureDao factureDao, IParametresDao parametresDao, IUtilisateurDao utilisateurDao,
                              IFacturationMetier facturationMetier, IRisqueRetardMetier risqueRetardMetier) {
        this.locationDao = locationDao;
        this.reservationDao = reservationDao;
        this.vehiculeDao = vehiculeDao;
        this.factureDao = factureDao;
        this.parametresDao = parametresDao;
        this.utilisateurDao = utilisateurDao;
        this.facturationMetier = facturationMetier;
        this.risqueRetardMetier = risqueRetardMetier;
    }

    @Override
    public Location demarrer(Long idReservation, Long idAgent, Integer kmDepart, Integer carburantDepart) {
        verifierCarburant(carburantDepart);
        Location location = TransactionMetier.executer(() -> {
            Agent agent = chargerAgent(idAgent);
            Reservation r = idReservation == null ? null : reservationDao.findByIdPourMiseAJour(idReservation);
            if (r == null) {
                throw new MetierException("Réservation introuvable.");
            }
            if (r.getStatut() != StatutReservation.CONFIRMEE) {
                throw new MetierException("Seule une réservation confirmée peut démarrer (statut "
                        + r.getStatut() + ").");
            }
            LocalDate aujourdhui = LocalDate.now();
            if (aujourdhui.isBefore(r.getDateDebut())) {
                throw new MetierException("La location commence le " + r.getDateDebut() + " : trop tôt.");
            }
            int grace = parametres().getDelaiGrace();
            if (aujourdhui.isAfter(r.getDateDebut().plusDays(grace))) {
                r.setStatut(StatutReservation.EXPIREE);
                // L'expiration est enregistrée, puis on signale l'erreur à l'agent
                return null;
            }

            Vehicule v = vehiculeDao.findByIdPourMiseAJour(r.getVehicule().getId());
            if (v.getStatut() == StatutVehicule.LOUE) {
                throw new MetierException("Le véhicule n'a pas encore été rendu par le client précédent.");
            }
            if (v.getStatut() == StatutVehicule.EN_MAINTENANCE) {
                throw new MetierException("Le véhicule est en maintenance.");
            }
            if (kmDepart == null || kmDepart < v.getKilometrage()) {
                throw new MetierException("Le kilométrage de départ ne peut pas être inférieur au compteur ("
                        + v.getKilometrage() + " km).");
            }

            Location l = new Location();
            l.setReservation(r);
            l.setAgent(agent);
            l.setDateDepart(LocalDateTime.now());
            l.setKmDepart(kmDepart);
            l.setCarburantDepart(carburantDepart);
            l.setDateRetourPrevue(r.getDateFin());
            l.setStatut(StatutLocation.EN_COURS);
            l.setRisqueRetard(predireRetard(r.getId()));
            locationDao.save(l);

            r.setStatut(StatutReservation.CONVERTIE);
            v.setStatut(StatutVehicule.LOUE);
            v.setKilometrage(kmDepart);
            return l;
        });
        if (location == null) {
            // Le statut EXPIREE a été enregistré par la transaction ci-dessus
            throw new MetierException("Le délai de retrait est dépassé : la réservation est expirée.");
        }
        return location;
    }

    @Override
    public Facture enregistrerRetour(Long idLocation, LocalDateTime dateRetour, Integer kmRetour,
                                     Integer carburantRetour) {
        verifierCarburant(carburantRetour);
        LocalDateTime retour = dateRetour == null ? LocalDateTime.now() : dateRetour;
        if (retour.isAfter(LocalDateTime.now().plusMinutes(5))) {
            throw new MetierException("La date de retour ne peut pas être dans le futur.");
        }
        return TransactionMetier.executer(() -> {
            Location l = idLocation == null ? null : locationDao.findById(idLocation);
            if (l == null) {
                throw new MetierException("Location introuvable.");
            }
            if (l.getStatut() != StatutLocation.EN_COURS) {
                throw new MetierException("Cette location est déjà clôturée.");
            }
            if (retour.isBefore(l.getDateDepart())) {
                throw new MetierException("La date de retour est antérieure au départ.");
            }
            if (kmRetour == null || kmRetour < l.getKmDepart()) {
                throw new MetierException("Le kilométrage de retour doit être au moins égal au départ ("
                        + l.getKmDepart() + " km).");
            }

            l.cloturer(retour, kmRetour, carburantRetour);

            Vehicule v = vehiculeDao.findByIdPourMiseAJour(l.getReservation().getVehicule().getId());
            v.setKilometrage(kmRetour);
            if (v.getStatut() == StatutVehicule.LOUE) {
                v.setStatut(StatutVehicule.DISPONIBLE);
            }

            Facture f = facturationMetier.calculerFacture(l, parametres());
            factureDao.save(f);
            // Charge le client pendant la transaction : il est affiché sur la facture
            l.getReservation().getClient().getNomComplet();
            return f;
        });
    }

    @Override
    public List<Location> locationsEnCours() {
        return locationDao.findEnCours();
    }

    @Override
    public List<Location> historiqueAgent(Long idAgent) {
        return locationDao.findByAgent(idAgent);
    }

    @Override
    public List<LigneLocation> historiqueAgentAvecFactures(Long idAgent) {
        if (idAgent == null) {
            throw new MetierException("Agent inconnu.");
        }
        return avecFactures(locationDao.findHistoriqueAgent(idAgent));
    }

    @Override
    public List<LigneLocation> toutesLesLocations(StatutLocation statut, int max) {
        if (max < 1 || max > 1000) {
            throw new MetierException("Le nombre de lignes doit être entre 1 et 1000.");
        }
        return avecFactures(locationDao.findToutes(statut, max));
    }

    /** Associe à chaque location sa facture (une seule requête pour toutes les factures). */
    private List<LigneLocation> avecFactures(List<Location> locations) {
        java.util.Map<Long, Facture> parLocation = new java.util.HashMap<>();
        java.util.List<Long> ids = new java.util.ArrayList<>();
        for (Location l : locations) {
            ids.add(l.getId());
        }
        for (Facture f : factureDao.findByLocations(ids)) {
            parLocation.put(f.getLocation().getId(), f);
        }
        java.util.List<LigneLocation> lignes = new java.util.ArrayList<>();
        for (Location l : locations) {
            lignes.add(new LigneLocation(l, parLocation.get(l.getId())));
        }
        return lignes;
    }

    // ------------------------------------------------------------------ Outils

    private Double predireRetard(Long idReservation) {
        if (risqueRetardMetier == null) {
            return null;
        }
        try {
            PredictionRetard p = risqueRetardMetier.predire(idReservation);
            return p == null ? null : p.getProbabiliteRetard();
        } catch (RuntimeException e) {
            // Prédiction indisponible : le départ n'est jamais bloqué par l'IA
            return null;
        }
    }

    private Agent chargerAgent(Long idAgent) {
        Utilisateur u = idAgent == null ? null : utilisateurDao.findById(idAgent);
        if (!(u instanceof Agent)) {
            throw new MetierException("Seul un agent peut gérer les départs et retours.");
        }
        return (Agent) u;
    }

    private Parametres parametres() {
        Parametres p = parametresDao.get();
        if (p == null) {
            throw new MetierException("Paramètres de l'agence introuvables.");
        }
        return p;
    }

    private static void verifierCarburant(Integer carburant) {
        if (carburant == null || carburant < 0 || carburant > 100) {
            throw new MetierException("Le niveau de carburant doit être entre 0 et 100 %.");
        }
    }
}
