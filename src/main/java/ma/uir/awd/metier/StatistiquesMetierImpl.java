package ma.uir.awd.metier;

import ma.uir.awd.dao.FactureDaoImpl;
import ma.uir.awd.dao.IFactureDao;
import ma.uir.awd.dao.IVehiculeDao;
import ma.uir.awd.dao.VehiculeDaoImpl;
import ma.uir.awd.model.StatutVehicule;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class StatistiquesMetierImpl implements IStatistiquesMetier {

    private final IFactureDao factureDao;
    private final IVehiculeDao vehiculeDao;

    public StatistiquesMetierImpl() {
        this(new FactureDaoImpl(), new VehiculeDaoImpl());
    }

    public StatistiquesMetierImpl(IFactureDao factureDao, IVehiculeDao vehiculeDao) {
        this.factureDao = factureDao;
        this.vehiculeDao = vehiculeDao;
    }

    @Override
    public Map<String, Double> revenuParMois(Integer annee) {
        if (annee == null) {
            throw new MetierException("Choisissez une année.");
        }
        // Les 12 mois sont toujours présents (0 si aucune facture), pour le graphique
        Map<String, Double> resultat = new LinkedHashMap<>();
        for (int mois = 1; mois <= 12; mois++) {
            resultat.put(String.format("%04d-%02d", annee, mois), 0.0);
        }
        resultat.putAll(factureDao.revenuParMois(annee));
        return resultat;
    }

    @Override
    public Map<String, Double> revenuParCategorie(LocalDate debut, LocalDate fin) {
        VehiculeMetierImpl.verifierPeriode(debut, fin);
        return factureDao.revenuParCategorie(debut, fin);
    }

    @Override
    public Map<String, Long> vehiculesParStatut() {
        Map<String, Long> resultat = new LinkedHashMap<>();
        for (StatutVehicule s : StatutVehicule.values()) {
            resultat.put(s.name(), (long) vehiculeDao.findByStatut(s).size());
        }
        return resultat;
    }
}
