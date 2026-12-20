package ma.uir.awd.metier;

import ma.uir.awd.model.Facture;
import ma.uir.awd.model.Location;

/** Une location et sa facture (null tant que le véhicule n'est pas rendu), pour les historiques. */
public class LigneLocation {

    private final Location location;
    private final Facture facture;

    public LigneLocation(Location location, Facture facture) {
        this.location = location;
        this.facture = facture;
    }

    public Location getLocation() { return location; }
    public Facture getFacture() { return facture; }
}
