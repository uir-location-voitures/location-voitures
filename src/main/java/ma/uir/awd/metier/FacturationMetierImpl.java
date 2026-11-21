package ma.uir.awd.metier;

import ma.uir.awd.model.Equipement;
import ma.uir.awd.model.Facture;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Parametres;
import ma.uir.awd.model.Reservation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Calcul de la facture (même formule que le script generer_donnees.py) :
 *  montantLocation    = nbJours x tarifJournalier
 *  montantEquipements = nbJours x somme(prixJournalier des équipements)
 *  penalitesRetard    = joursRetard x tarifJournalier x (1 + tauxPenaliteRetard)
 *  HT = location + équipements + pénalités ; TVA = HT x tauxTva ; TTC = HT + TVA
 * Montants arrondis à 2 décimales (HALF_UP).
 */
public class FacturationMetierImpl implements IFacturationMetier {

    @Override
    public Facture calculerFacture(Location location, Parametres parametres) {
        if (location == null || location.getReservation() == null) {
            throw new MetierException("Location introuvable pour la facturation.");
        }
        if (location.getDateRetourEffective() == null) {
            throw new MetierException("La location doit être clôturée avant d'être facturée.");
        }
        if (parametres == null) {
            throw new MetierException("Paramètres de l'agence introuvables.");
        }

        Reservation r = location.getReservation();
        BigDecimal tarif = r.getVehicule().getTarifJournalier();
        int nbJours = (int) Math.max(1, r.getNbJours());
        int joursRetard = (int) location.getJoursRetard();

        BigDecimal montantLocation = calculerMontantLocation(tarif, nbJours);
        BigDecimal montantEquipements = calculerMontantEquipements(r, nbJours);
        BigDecimal penalites = calculerPenalites(joursRetard, tarif, parametres.getTauxPenaliteRetard());

        BigDecimal ht = arrondir(montantLocation.add(montantEquipements).add(penalites));
        BigDecimal tva = arrondir(ht.multiply(parametres.getTauxTva()));
        BigDecimal ttc = arrondir(ht.add(tva));

        Facture f = new Facture();
        f.setLocation(location);
        f.setDateEmission(LocalDateTime.now());
        f.setNumero(genererNumero(location));
        f.setNbJours(nbJours);
        f.setMontantLocation(montantLocation);
        f.setMontantEquipements(montantEquipements);
        f.setJoursRetard(joursRetard);
        f.setPenalitesRetard(penalites);
        f.setTauxTva(parametres.getTauxTva());
        f.setMontantHt(ht);
        f.setMontantTva(tva);
        f.setMontantTtc(ttc);
        return f;
    }

    private BigDecimal calculerMontantLocation(BigDecimal tarif, int nbJours) {
        return arrondir(tarif.multiply(BigDecimal.valueOf(nbJours)));
    }

    private BigDecimal calculerMontantEquipements(Reservation r, int nbJours) {
        BigDecimal parJour = BigDecimal.ZERO;
        for (Equipement e : r.getEquipements()) {
            parJour = parJour.add(e.getPrixJournalier());
        }
        return arrondir(parJour.multiply(BigDecimal.valueOf(nbJours)));
    }

    private BigDecimal calculerPenalites(int joursRetard, BigDecimal tarif, BigDecimal taux) {
        if (joursRetard <= 0) {
            return arrondir(BigDecimal.ZERO);
        }
        return arrondir(BigDecimal.valueOf(joursRetard)
                .multiply(tarif)
                .multiply(BigDecimal.ONE.add(taux)));
    }

    /** FAC-AAAA-NNNNNN : l'identifiant de la location garantit l'unicité (1 facture par location). */
    private String genererNumero(Location location) {
        return String.format("FAC-%d-%06d", LocalDateTime.now().getYear(), location.getId());
    }

    private static BigDecimal arrondir(BigDecimal montant) {
        return montant.setScale(2, RoundingMode.HALF_UP);
    }
}
