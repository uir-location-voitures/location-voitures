package ma.uir.awd.metier.ml;

import ma.uir.awd.metier.ml.EvaluateurModele.Exemple;
import ma.uir.awd.model.Client;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.TypeBoite;
import ma.uir.awd.model.Vehicule;

import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Variables du modèle RETARD (connues au pick-up). Cible : retour après la date prévue. */
public final class ExtracteurRetard {

    public static final String[] NOMS = {
            "nbJours", "delaiAnticipation", "kmEstime", "kmParJour", "nbEquipements",
            "tarifJournalier", "nbPlaces", "boiteAuto", "moisDebut", "estEte",
            "jourSemaineFin", "ageClient", "anciennetePermis",
            "nbLocationsPassees", "nbRetardsPasses", "tauxRetardPasse"
    };

    private ExtracteurRetard() {
    }

    /** Jeu d'entraînement à partir des locations terminées (réservation, client, véhicule déjà chargés). */
    public static List<Exemple> depuisLocations(List<Location> terminees, Map<Long, Integer> nbEquipements) {
        Map<Long, List<Location>> parClient = new HashMap<>();
        for (Location l : terminees) {
            parClient.computeIfAbsent(l.getReservation().getClient().getId(), k -> new ArrayList<>()).add(l);
        }
        List<Exemple> exemples = new ArrayList<>();
        for (Location l : terminees) {
            Reservation r = l.getReservation();
            double[] x = vecteur(r, parClient.get(r.getClient().getId()), nbEquipements.getOrDefault(r.getId(), 0));
            exemples.add(new Exemple(l.getDateDepart(), x, l.getJoursRetard() > 0));
        }
        exemples.sort((a, b) -> a.date.compareTo(b.date));
        return exemples;
    }

    /**
     * @param locationsClient locations terminées du client (celles rendues avant le début de r seront comptées)
     */
    public static double[] vecteur(Reservation r, List<Location> locationsClient, int nbEquipements) {
        LocalDate debut = r.getDateDebut();

        int passees = 0;
        int retards = 0;
        for (Location h : locationsClient) {
            if (h.getDateRetourEffective() == null || !h.getDateRetourEffective().toLocalDate().isBefore(debut)) {
                continue;
            }
            passees++;
            if (h.getJoursRetard() > 0) {
                retards++;
            }
        }

        Vehicule v = r.getVehicule();
        Client c = r.getClient();
        long nbJours = Math.max(1, r.getNbJours());
        int mois = debut.getMonthValue();

        return new double[]{
                nbJours,
                Math.max(0, ChronoUnit.DAYS.between(r.getDateCreation().toLocalDate(), debut)),
                r.getKmEstime(),
                (double) r.getKmEstime() / nbJours,
                nbEquipements,
                v.getTarifJournalier().doubleValue(),
                v.getNbPlaces(),
                v.getBoiteVitesse() == TypeBoite.AUTOMATIQUE ? 1 : 0,
                mois,
                (mois == 7 || mois == 8) ? 1 : 0,
                r.getDateFin().getDayOfWeek().getValue(),
                Period.between(c.getDateNaissance(), debut).getYears(),
                Math.max(0, Period.between(c.getDatePermis(), debut).getYears()),
                passees,
                retards,
                passees == 0 ? 0 : (double) retards / passees
        };
    }
}