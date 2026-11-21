package ma.uir.awd.web;

import ma.uir.awd.metier.AdministrationMetierImpl;
import ma.uir.awd.metier.IAdministrationMetier;
import ma.uir.awd.metier.IVehiculeMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.VehiculeMetierImpl;
import ma.uir.awd.model.Categorie;
import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.Maintenance;
import ma.uir.awd.model.TypeBoite;
import ma.uir.awd.model.TypeCarburant;
import ma.uir.awd.model.TypeMaintenance;
import ma.uir.awd.model.Vehicule;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Client : recherche de véhicules disponibles.
 * Agent  : gestion de la flotte et des maintenances.
 */
public class VehiculeAction extends BaseAction {

    private final IVehiculeMetier vehiculeMetier = new VehiculeMetierImpl();
    private final IAdministrationMetier administrationMetier = new AdministrationMetierImpl();

    // Recherche (client)
    private String dateDebut;
    private String dateFin;
    private String categorieId;
    private String carburant;
    private String boite;
    private String prixMax;

    // Formulaire véhicule (agent)
    private Long id;
    private String marque;
    private String modele;
    private String immatriculation;
    private String nbPlaces;
    private String tarifJournalier;
    private String kilometrage;

    // Maintenance (agent)
    private Long idMaintenance;
    private String typeMaintenance;
    private String debutMaintenance;
    private String finMaintenance;
    private String cout;
    private String description;

    // Données affichées
    private List<Vehicule> vehicules = Collections.emptyList();
    private List<Categorie> categories = Collections.emptyList();
    private List<Maintenance> maintenances = Collections.emptyList();
    private Vehicule vehicule;

    // ================================================================ Client

    public String recherche() {
        categories = administrationMetier.categories();
        if (vide(dateDebut) && vide(dateFin)) {
            // Valeurs proposées : demain, pour 3 jours
            dateDebut = LocalDate.now().plusDays(1).toString();
            dateFin = LocalDate.now().plusDays(4).toString();
        }
        try {
            CritereRecherche c = new CritereRecherche();
            c.setDateDebut(date(dateDebut, "date de début"));
            c.setDateFin(date(dateFin, "date de fin"));
            c.setCategorieId(entierLong(categorieId, "catégorie"));
            c.setCarburant(vide(carburant) ? null : TypeCarburant.valueOf(carburant));
            c.setBoite(vide(boite) ? null : TypeBoite.valueOf(boite));
            c.setPrixMax(decimal(prixMax, "prix maximum"));
            vehicules = vehiculeMetier.rechercher(c);
            return SUCCESS;
        } catch (MetierException e) {
            return erreur(e, SUCCESS);
        }
    }

    // ================================================================ Agent : flotte

    public String flotte() {
        vehicules = vehiculeMetier.rechercher(null);
        return SUCCESS;
    }

    public String formulaire() {
        categories = administrationMetier.categories();
        if (id != null) {
            // rechercher() charge la catégorie avec le véhicule (JOIN FETCH)
            vehicule = vehiculeMetier.rechercher(null).stream()
                    .filter(v -> v.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new MetierException("Véhicule introuvable."));
            remplirChamps(vehicule);
        }
        return INPUT;
    }

    public String enregistrer() {
        try {
            Vehicule v = new Vehicule();
            v.setId(id);
            Categorie c = new Categorie();
            c.setId(entierLong(categorieId, "catégorie"));
            v.setCategorie(c.getId() == null ? null : c);
            v.setMarque(marque);
            v.setModele(modele);
            v.setImmatriculation(immatriculation);
            v.setCarburant(vide(carburant) ? null : TypeCarburant.valueOf(carburant));
            v.setBoiteVitesse(vide(boite) ? null : TypeBoite.valueOf(boite));
            v.setNbPlaces(entier(nbPlaces, "nombre de places"));
            v.setTarifJournalier(decimal(tarifJournalier, "tarif journalier"));
            v.setKilometrage(entier(kilometrage, "kilométrage"));
            if (id == null) {
                vehiculeMetier.ajouter(v);
                flash("Véhicule ajouté.");
            } else {
                vehiculeMetier.modifier(v);
                flash("Véhicule modifié.");
            }
            return SUCCESS;
        } catch (MetierException e) {
            categories = administrationMetier.categories();
            return erreur(e, INPUT);
        }
    }

    public String supprimer() {
        try {
            vehiculeMetier.supprimer(id);
            flash("Véhicule supprimé.");
        } catch (MetierException e) {
            flash("Erreur : " + e.getMessage());
        }
        return SUCCESS;
    }

    // ================================================================ Agent : maintenance

    public String maintenances() {
        vehicule = vehiculeMetier.trouver(id);
        maintenances = vehiculeMetier.historiqueMaintenance(id);
        if (vide(debutMaintenance)) {
            debutMaintenance = LocalDate.now().toString();
        }
        return SUCCESS;
    }

    public String mettreEnMaintenance() {
        try {
            Maintenance m = new Maintenance();
            m.setType(vide(typeMaintenance) ? null : TypeMaintenance.valueOf(typeMaintenance));
            m.setDateDebut(date(debutMaintenance, "début"));
            m.setDateFin(date(finMaintenance, "fin"));
            m.setCout(decimal(cout, "coût"));
            m.setDescription(description);
            vehiculeMetier.mettreEnMaintenance(id, m);
            flash("Maintenance enregistrée.");
            return SUCCESS;
        } catch (MetierException e) {
            addActionError(e.getMessage());
            maintenances();
            return INPUT;
        }
    }

    public String terminerMaintenance() {
        try {
            vehiculeMetier.terminerMaintenance(idMaintenance);
            flash("Maintenance terminée : le véhicule est de nouveau disponible.");
        } catch (MetierException e) {
            flash("Erreur : " + e.getMessage());
        }
        return SUCCESS;
    }

    private void remplirChamps(Vehicule v) {
        categorieId = String.valueOf(v.getCategorie().getId());
        marque = v.getMarque();
        modele = v.getModele();
        immatriculation = v.getImmatriculation();
        carburant = v.getCarburant().name();
        boite = v.getBoiteVitesse().name();
        nbPlaces = String.valueOf(v.getNbPlaces());
        tarifJournalier = v.getTarifJournalier().toPlainString();
        kilometrage = String.valueOf(v.getKilometrage());
    }

    // Listes pour les menus déroulants
    public TypeCarburant[] getCarburants() { return TypeCarburant.values(); }
    public TypeBoite[] getBoites() { return TypeBoite.values(); }
    public TypeMaintenance[] getTypesMaintenance() { return TypeMaintenance.values(); }

    public List<Vehicule> getVehicules() { return vehicules; }
    public List<Categorie> getCategories() { return categories; }
    public List<Maintenance> getMaintenances() { return maintenances; }
    public Vehicule getVehicule() { return vehicule; }

    public String getDateDebut() { return dateDebut; }
    public void setDateDebut(String dateDebut) { this.dateDebut = dateDebut; }
    public String getDateFin() { return dateFin; }
    public void setDateFin(String dateFin) { this.dateFin = dateFin; }
    public String getCategorieId() { return categorieId; }
    public void setCategorieId(String categorieId) { this.categorieId = categorieId; }
    public String getCarburant() { return carburant; }
    public void setCarburant(String carburant) { this.carburant = carburant; }
    public String getBoite() { return boite; }
    public void setBoite(String boite) { this.boite = boite; }
    public String getPrixMax() { return prixMax; }
    public void setPrixMax(String prixMax) { this.prixMax = prixMax; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }
    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }
    public String getNbPlaces() { return nbPlaces; }
    public void setNbPlaces(String nbPlaces) { this.nbPlaces = nbPlaces; }
    public String getTarifJournalier() { return tarifJournalier; }
    public void setTarifJournalier(String tarifJournalier) { this.tarifJournalier = tarifJournalier; }
    public String getKilometrage() { return kilometrage; }
    public void setKilometrage(String kilometrage) { this.kilometrage = kilometrage; }
    public Long getIdMaintenance() { return idMaintenance; }
    public void setIdMaintenance(Long idMaintenance) { this.idMaintenance = idMaintenance; }
    public String getTypeMaintenance() { return typeMaintenance; }
    public void setTypeMaintenance(String typeMaintenance) { this.typeMaintenance = typeMaintenance; }
    public String getDebutMaintenance() { return debutMaintenance; }
    public void setDebutMaintenance(String debutMaintenance) { this.debutMaintenance = debutMaintenance; }
    public String getFinMaintenance() { return finMaintenance; }
    public void setFinMaintenance(String finMaintenance) { this.finMaintenance = finMaintenance; }
    public String getCout() { return cout; }
    public void setCout(String cout) { this.cout = cout; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
