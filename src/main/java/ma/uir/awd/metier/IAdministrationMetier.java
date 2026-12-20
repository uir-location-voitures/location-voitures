package ma.uir.awd.metier;

import ma.uir.awd.model.Categorie;
import ma.uir.awd.model.Equipement;
import ma.uir.awd.model.Parametres;

import java.math.BigDecimal;
import java.util.List;

/** Paramètres de l'agence, catégories et équipements (administrateur). */
public interface IAdministrationMetier {

    Parametres parametres();

    Parametres modifierParametres(BigDecimal tauxTva, BigDecimal tauxPenaliteRetard,
                                  Integer delaiGrace, Integer maxReservationsEnCours);

    List<Categorie> categories();

    Categorie ajouterCategorie(String libelle, String description);

    Categorie modifierCategorie(Long idCategorie, String libelle, String description);

    /** Refusée si des véhicules appartiennent encore à la catégorie. */
    void supprimerCategorie(Long idCategorie);

    /** Nombre de véhicules de chaque catégorie (id -> nombre), pour la page des catégories. */
    java.util.Map<Long, Long> nombreVehiculesParCategorie();

    /** Équipements proposés au client lors de la réservation. */
    List<Equipement> equipementsActifs();
}
