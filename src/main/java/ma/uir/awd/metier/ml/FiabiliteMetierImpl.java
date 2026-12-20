package ma.uir.awd.metier.ml;

import ma.uir.awd.dao.IModelePredictionDao;
import ma.uir.awd.dao.IReservationDao;
import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.dao.ModelePredictionDaoImpl;
import ma.uir.awd.dao.ReservationDaoImpl;
import ma.uir.awd.dao.UtilisateurDaoImpl;
import ma.uir.awd.metier.TransactionMetier;
import ma.uir.awd.metier.ml.EvaluateurModele.Exemple;
import ma.uir.awd.metier.ml.PersistanceModele.ModeleSauvegarde;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.TypeModele;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Map;

/** Modèle FIABILITE : Random Forest (Weka) qui estime le risque qu'une réservation ne soit pas honorée. */
public class FiabiliteMetierImpl extends ModeleIAAbstrait implements IFiabiliteMetier {

    private static final Logger LOG = LogManager.getLogger(FiabiliteMetierImpl.class);

    private final IReservationDao reservationDao;

    public FiabiliteMetierImpl() {
        this(new ReservationDaoImpl(), new ModelePredictionDaoImpl(), new UtilisateurDaoImpl());
    }

    public FiabiliteMetierImpl(IReservationDao reservationDao, IModelePredictionDao modeleDao,
                               IUtilisateurDao utilisateurDao) {
        super(modeleDao, utilisateurDao);
        this.reservationDao = reservationDao;
    }

    @Override
    public ScoreFiabilite evaluer(Reservation reservation) {
        ModeleSauvegarde modele = modeleActif(TypeModele.FIABILITE);
        if (modele == null) {
            return null;
        }
        List<Reservation> historique = reservationDao.findByClient(reservation.getClient().getId());
        double[] x = ExtracteurFiabilite.vecteur(reservation, historique, reservation.getEquipements().size());
        return new ScoreFiabilite(probabilite(modele, x), ExtracteurFiabilite.facteurs(x));
    }

    @Override
    public MetriquesModele entrainer(Long idAdministrateur) {
        verifierAdministrateur(idAdministrateur);

        // Lecture du jeu de données par la couche DAO (dans une transaction pour les chargements paresseux)
        List<Exemple> exemples = TransactionMetier.executer(() -> {
            List<Reservation> cloturees = reservationDao.findCloturees();
            Map<Long, Integer> equipements = reservationDao.compterEquipementsParReservation();
            return ExtracteurFiabilite.depuisReservations(cloturees, equipements);
        });

        MetriquesModele m = entrainerEtEnregistrer(TypeModele.FIABILITE, exemples,
                ExtracteurFiabilite.NOMS, idAdministrateur);
        if (m.battBaseline()) {
            recalculerEnAttente();
        }
        return m;
    }

    @Override
    public MetriquesModele dernieresMetriques() {
        return metriquesDuDernier(TypeModele.FIABILITE);
    }

    /** Remplit le risque des réservations EN_ATTENTE (file d'attente de l'agent) avec le nouveau modèle. */
    private void recalculerEnAttente() {
        try {
            TransactionMetier.executer(() -> {
                for (Reservation r : reservationDao.findEnAttente()) {
                    try {
                        ScoreFiabilite s = evaluer(r);
                        r.setRisqueNonHonoree(s == null ? null : s.getProbabiliteNonHonoree());
                    } catch (RuntimeException e) {
                        LOG.warn("Risque non recalculé pour la réservation {} : {}", r.getId(), e.getMessage());
                    }
                }
            });
        } catch (RuntimeException e) {
            LOG.warn("Recalcul des réservations en attente impossible : {}", e.getMessage());
        }
    }
}