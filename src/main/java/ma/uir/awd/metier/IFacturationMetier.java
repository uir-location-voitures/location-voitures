package ma.uir.awd.metier;

import ma.uir.awd.model.Facture;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Parametres;

public interface IFacturationMetier {

    /**
     * Calcule la facture d'une location clôturée (sans l'enregistrer).
     * HT = jours x tarif + équipements + pénalités ; TVA = HT x taux ; TTC = HT + TVA.
     */
    Facture calculerFacture(Location location, Parametres parametres);
}
