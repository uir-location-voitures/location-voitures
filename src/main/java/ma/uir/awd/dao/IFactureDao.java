
package ma.uir.awd.dao;

import ma.uir.awd.model.Facture;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface IFactureDao
        extends IGenericDao<Facture, Long> {

    List<Facture> findByClient(Long idClient);

    Map<String, Double> revenuParMois(Integer annee);

    Map<String, Double> revenuParCategorie(
            LocalDate debut,
            LocalDate fin
    );

    /** Facture avec location, réservation, client, véhicule et agent chargés (affichage). */
    Facture findDetail(Long idFacture);

    /** Factures des locations données (pour afficher le lien « facture » dans un historique). */
    List<Facture> findByLocations(List<Long> idsLocations);
}
