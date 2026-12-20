package ma.uir.awd.metier.ml;

import ma.uir.awd.metier.ml.EvaluateurModele.Exemple;
import ma.uir.awd.model.Client;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.StatutReservation;
import ma.uir.awd.model.TypeBoite;
import ma.uir.awd.model.Vehicule;

import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Variables du modèle FIABILITE (connues au moment de la réservation). Cible : réservation non honorée. */
public final class ExtracteurFiabilite {

    public static final String[] NOMS = {
            "nbJours", "delaiAnticipation", "kmEstime", "kmParJour", "nbEquipements",
            "tarifJournalier", "nbPlaces", "boiteAuto", "moisDebut", "jourSemaineDebut",
            "ageClient", "anciennetePermis", "nbHonoreesPassees", "nbNonHonoreesPassees", "tauxNonHonore"
    };
    private static final int I_DELAI = 1, I_KM_JOUR = 3, I_HONOREES = 12, I_NON_HONOREES = 13;

    private ExtracteurFiabilite() {
    }

    /** Une réservation est non honorée si elle a été annulée ou a expiré (donc pas CONVERTIE). */
    static boolean estNonHonoree(Reservation r) {
        return r.getStatut() != StatutReservation.CONVERTIE;
    }

    /** Jeu d'entraînement à partir des réservations clôturées (triées par date de création). */
    public static List<Exemple> depuisReservations(List<Reservation> cloturees, Map<Long, Integer> nbEquipements) {
        Map<Long, List<Reservation>> parClient = new HashMap<>();
        for (Reservation r : cloturees) {
            parClient.computeIfAbsent(r.getClient().getId(), k -> new ArrayList<>()).add(r);
        }
        List<Exemple> exemples = new ArrayList<>();
        for (Reservation r : cloturees) {
            double[] x = vecteur(r, parClient.get(r.getClient().getId()), nbEquipements.getOrDefault(r.getId(), 0));
            exemples.add(new Exemple(r.getDateCreation(), x, estNonHonoree(r)));
        }
        return exemples;
    }

    /**
     * @param historiqueClient réservations du client (la liste peut contenir r elle-même et des réservations
     *                         futures : elles sont ignorées)
     */
    public static double[] vecteur(Reservation r, List<Reservation> historiqueClient, int nbEquipements) {
        LocalDate creation = r.getDateCreation().toLocalDate();

        int honorees = 0;
        int nonHonorees = 0;
        for (Reservation h : historiqueClient) {
            if (Objects.equals(h.getId(), r.getId())) {
                continue;
            }
            StatutReservation s = h.getStatut();
            boolean issueConnue = s == StatutReservation.CONVERTIE || s == StatutReservation.ANNULEE
                    || s == StatutReservation.EXPIREE;
            if (!issueConnue || !h.getDateDebut().isBefore(creation)) {
                continue;
            }
            if (s == StatutReservation.CONVERTIE) {
                honorees++;
            } else {
                nonHonorees++;
            }
        }
        int total = honorees + nonHonorees;

        Vehicule v = r.getVehicule();
        Client c = r.getClient();
        long nbJours = Math.max(1, r.getNbJours());

        return new double[]{
                nbJours,
                Math.max(0, ChronoUnit.DAYS.between(creation, r.getDateDebut())),
                r.getKmEstime(),
                (double) r.getKmEstime() / nbJours,
                nbEquipements,
                v.getTarifJournalier().doubleValue(),
                v.getNbPlaces(),
                v.getBoiteVitesse() == TypeBoite.AUTOMATIQUE ? 1 : 0,
                r.getDateDebut().getMonthValue(),
                r.getDateDebut().getDayOfWeek().getValue(),
                Period.between(c.getDateNaissance(), creation).getYears(),
                Math.max(0, Period.between(c.getDatePermis(), creation).getYears()),
                honorees,
                nonHonorees,
                total == 0 ? 0 : (double) nonHonorees / total
        };
    }

    /** Raisons lisibles affichées à l'agent. */
    public static List<String> facteurs(double[] x) {
        List<String> f = new ArrayList<>();
        int honorees = (int) x[I_HONOREES];
        int non = (int) x[I_NON_HONOREES];
        if (non > 0) {
            f.add(non + " réservation(s) non honorée(s) par le passé (annulée ou expirée)");
        }
        if (honorees + non == 0) {
            f.add("Aucun historique avec l'agence");
        }
        if (x[I_DELAI] > 20) {
            f.add("Réservation faite " + (int) x[I_DELAI] + " jours à l'avance");
        }
        if (x[I_KM_JOUR] > 170) {
            f.add("Kilométrage estimé élevé (" + Math.round(x[I_KM_JOUR]) + " km/jour)");
        }
        return f;
    }
}