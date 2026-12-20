package ma.uir.awd.metier;

import ma.uir.awd.model.Facture;

import java.util.List;

/** Consultation des factures : client (les siennes), agent et administrateur (toutes). */
public interface IFactureMetier {

    /** Factures d'un client, plus récentes d'abord. */
    List<Facture> facturesClient(Long idClient);

    /**
     * Facture d'un client : refusée si elle appartient à un autre client
     * (un client ne peut pas lire la facture d'un autre en changeant l'id dans l'URL).
     */
    Facture factureDuClient(Long idFacture, Long idClient);

    /** Facture complète (agent, administrateur). */
    Facture facture(Long idFacture);
}
