package ma.uir.awd.web;

import ma.uir.awd.metier.FactureMetierImpl;
import ma.uir.awd.metier.IFactureMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.model.Facture;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

/**
 * Factures côté client (les siennes uniquement) et côté administrateur (toutes).
 * Le contrôle « cette facture appartient-elle au client ? » est fait dans la couche métier.
 */
public class FactureAction extends BaseAction {

    private final IFactureMetier factureMetier = new FactureMetierImpl();

    private Long id;
    private Facture facture;
    private List<Facture> factures = Collections.emptyList();

    /** Client : liste de ses factures. */
    public String mesFactures() {
        factures = factureMetier.facturesClient(utilisateurId());
        return SUCCESS;
    }

    /** Client : détail d'une de ses factures (refusé pour la facture d'un autre client). */
    public String factureClient() {
        try {
            facture = factureMetier.factureDuClient(id, utilisateurId());
            return SUCCESS;
        } catch (MetierException e) {
            flash("Erreur : " + e.getMessage());
            return "liste";
        }
    }

    /** Administrateur : détail de n'importe quelle facture. */
    public String factureAdmin() {
        try {
            facture = factureMetier.facture(id);
            return SUCCESS;
        } catch (MetierException e) {
            flash("Erreur : " + e.getMessage());
            return "liste";
        }
    }

    public BigDecimal getTotalFactures() {
        return factures.stream().map(Facture::getMontantTtc).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Facture getFacture() { return facture; }
    public List<Facture> getFactures() { return factures; }
}
