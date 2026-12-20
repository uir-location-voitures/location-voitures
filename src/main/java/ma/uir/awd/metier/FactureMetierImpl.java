package ma.uir.awd.metier;

import ma.uir.awd.dao.FactureDaoImpl;
import ma.uir.awd.dao.IFactureDao;
import ma.uir.awd.model.Facture;

import java.util.List;

public class FactureMetierImpl implements IFactureMetier {

    private final IFactureDao factureDao;

    public FactureMetierImpl() {
        this(new FactureDaoImpl());
    }

    public FactureMetierImpl(IFactureDao factureDao) {
        this.factureDao = factureDao;
    }

    @Override
    public List<Facture> facturesClient(Long idClient) {
        if (idClient == null) {
            throw new MetierException("Client inconnu.");
        }
        return factureDao.findByClient(idClient);
    }

    @Override
    public Facture factureDuClient(Long idFacture, Long idClient) {
        Facture f = facture(idFacture);
        Long proprietaire = f.getLocation().getReservation().getClient().getId();
        if (!proprietaire.equals(idClient)) {
            throw new MetierException("Cette facture n'est pas accessible avec votre compte.");
        }
        return f;
    }

    @Override
    public Facture facture(Long idFacture) {
        Facture f = factureDao.findDetail(idFacture);
        if (f == null) {
            throw new MetierException("Facture introuvable.");
        }
        return f;
    }
}
