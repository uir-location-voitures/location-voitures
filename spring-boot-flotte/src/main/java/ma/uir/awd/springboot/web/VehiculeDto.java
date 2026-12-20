package ma.uir.awd.springboot.web;

import ma.uir.awd.model.Vehicule;

import java.math.BigDecimal;

/**
 * Données d'un véhicule envoyées en JSON. On n'envoie pas l'entité directement :
 * ses associations LAZY (catégorie, maintenances) ne doivent pas être sérialisées hors transaction.
 */
public record VehiculeDto(Long id, String marque, String modele, String immatriculation,
                          Long categorieId, String categorie, String carburant, String boite,
                          Integer nbPlaces, BigDecimal tarifJournalier, Integer kilometrage,
                          String statut, String photoUrl) {

    public static VehiculeDto de(Vehicule v, String categorie) {
        return new VehiculeDto(v.getId(), v.getMarque(), v.getModele(), v.getImmatriculation(),
                v.getCategorie() == null ? null : v.getCategorie().getId(), categorie,
                v.getCarburant().name(), v.getBoiteVitesse().name(), v.getNbPlaces(),
                v.getTarifJournalier(), v.getKilometrage(), v.getStatut().name(),
                "/api/vehicules/" + v.getId() + "/photo");
    }
}
