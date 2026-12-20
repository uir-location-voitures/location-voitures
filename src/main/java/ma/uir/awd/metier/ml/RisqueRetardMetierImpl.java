package ma.uir.awd.metier.ml;

import ma.uir.awd.dao.ILocationDao;
import ma.uir.awd.dao.IModelePredictionDao;
import ma.uir.awd.dao.IReservationDao;
import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.dao.LocationDaoImpl;
import ma.uir.awd.dao.ModelePredictionDaoImpl;
import ma.uir.awd.dao.ReservationDaoImpl;
import ma.uir.awd.dao.UtilisateurDaoImpl;
import ma.uir.awd.metier.TransactionMetier;
import ma.uir.awd.metier.ml.EvaluateurModele.Exemple;
import ma.uir.awd.metier.ml.PersistanceModele.ModeleSauvegarde;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.TypeModele;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Map;

/** Modèle RETARD : Random Forest (Weka) qui estime le risque de retour en retard, calculé au pick-up. */
public class RisqueRetardMetierImpl extends ModeleIAAbstrait implements IRisqueRetardMetier {

    private static final Logger LOG = LogManager.getLogger(RisqueRetardMetierImpl.class);

    private final IReservationDao reservationDao;
    private final ILocationDao locationDao;

    public RisqueRetardMetierImpl() {
        this(new ReservationDaoImpl(), new LocationDaoImpl(), new ModelePredictionDaoImpl(),
                new UtilisateurDaoImpl());
    }

    public RisqueRetardMetierImpl(IReservationDao reservationDao, ILocationDao locationDao,
                                  IModelePredictionDao modeleDao, IUtilisateurDao utilisateurDao) {
        super(modeleDao, utilisateurDao);
        this.reservationDao = reservationDao;
        this.locationDao = locationDao;
    }

    @Override
    public PredictionRetard predire(Long idReservation) {
        ModeleSauvegarde modele = modeleActif(TypeModele.RETARD);
        if (modele == null || idReservation == null) {
            return null;
        }
        Reservation r = reservationDao.findById(idReservation);
        if (r == null) {
            return null;
        }
        List<Location> historique = locationDao.findTermineesByClient(r.getClient().getId());
        double[] x = ExtracteurRetard.vecteur(r, historique, r.getEquipements().size());
        return new PredictionRetard(probabilite(modele, x));
    }

    @Override
    public MetriquesModele entrainer(Long idAdministrateur) {
        verifierAdministrateur(idAdministrateur);

        List<Exemple> exemples = TransactionMetier.executer(() -> {
            List<Location> terminees = locationDao.findTermineesPourEntrainement();
            Map<Long, Integer> equipements = reservationDao.compterEquipementsParReservation();
            return ExtracteurRetard.depuisLocations(terminees, equipements);
        });

        MetriquesModele m = entrainerEtEnregistrer(TypeModele.RETARD, exemples,
                ExtracteurRetard.NOMS, idAdministrateur);
        if (m.battBaseline()) {
            recalculerEnCours();
        }
        return m;
    }

    @Override
    public MetriquesModele dernieresMetriques() {
        return metriquesDuDernier(TypeModele.RETARD);
    }

    /** Remplit le risque des locations EN_COURS avec le nouveau modèle. */
    private void recalculerEnCours() {
        try {
            TransactionMetier.executer(() -> {
                for (Location l : locationDao.findEnCours()) {
                    try {
                        PredictionRetard p = predire(l.getReservation().getId());
                        l.setRisqueRetard(p == null ? null : p.getProbabiliteRetard());
                    } catch (RuntimeException e) {
                        LOG.warn("Risque non recalculé pour la location {} : {}", l.getId(), e.getMessage());
                    }
                }
            });
        } catch (RuntimeException e) {
            LOG.warn("Recalcul des locations en cours impossible : {}", e.getMessage());
        }
    }
}