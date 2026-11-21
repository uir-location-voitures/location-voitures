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

    /** Équipements proposés au client lors de la réservation. */
    List<Equipement> equipementsActifs();
}
