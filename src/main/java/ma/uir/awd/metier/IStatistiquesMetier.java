package ma.uir.awd.metier;

import java.time.LocalDate;
import java.util.Map;

/** Indicateurs du tableau de bord de l'administrateur. */
public interface IStatistiquesMetier {

    /** Chiffre d'affaires TTC par mois ("2025-07" -> montant). */
    Map<String, Double> revenuParMois(Integer annee);

    /** Chiffre d'affaires TTC par catégorie de véhicule sur [debut, fin[. */
    Map<String, Double> revenuParCategorie(LocalDate debut, LocalDate fin);

    /** Nombre de véhicules par statut (DISPONIBLE, LOUE, EN_MAINTENANCE). */
    Map<String, Long> vehiculesParStatut();
}
