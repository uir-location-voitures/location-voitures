package ma.uir.awd.springboot.web;

import ma.uir.awd.metier.IVehiculeMetier;
import ma.uir.awd.model.Categorie;
import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.TypeBoite;
import ma.uir.awd.model.TypeCarburant;
import ma.uir.awd.model.Vehicule;
import ma.uir.awd.springboot.repository.CategorieRepository;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * API REST du module flotte. Comme dans l'application Struts, le contrôleur
 * n'appelle QUE l'interface métier IVehiculeMetier (aucune règle ici).
 */
@RestController
@RequestMapping("/api")
public class VehiculeRestController {

    private final IVehiculeMetier vehiculeMetier;
    private final CategorieRepository categorieRepository;

    public VehiculeRestController(IVehiculeMetier vehiculeMetier, CategorieRepository categorieRepository) {
        this.vehiculeMetier = vehiculeMetier;
        this.categorieRepository = categorieRepository;
    }

    /** Catalogue avec filtres facultatifs ; avec une période, seulement les véhicules disponibles. */
    @GetMapping("/vehicules")
    public List<VehiculeDto> lister(@RequestParam(required = false) Long categorieId,
                                    @RequestParam(required = false) TypeCarburant carburant,
                                    @RequestParam(required = false) TypeBoite boite,
                                    @RequestParam(required = false) BigDecimal prixMin,
                                    @RequestParam(required = false) BigDecimal prixMax,
                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        CritereRecherche c = new CritereRecherche();
        c.setCategorieId(categorieId);
        c.setCarburant(carburant);
        c.setBoite(boite);
        c.setPrixMin(prixMin);
        c.setPrixMax(prixMax);
        c.setDateDebut(debut);
        c.setDateFin(fin);
        Map<Long, String> libelles = libellesCategories();
        return vehiculeMetier.rechercher(c).stream()
                .map(v -> VehiculeDto.de(v, libelles.get(v.getCategorie().getId())))
                .collect(Collectors.toList());
    }

    @GetMapping("/vehicules/{id}")
    public VehiculeDto detail(@PathVariable Long id) {
        vehiculeMetier.trouver(id);   // MetierException (400) si l'id n'existe pas
        Map<Long, String> libelles = libellesCategories();
        // rechercher() charge la catégorie (JOIN FETCH) : pas d'accès LAZY hors transaction
        return vehiculeMetier.rechercher(null).stream()
                .filter(v -> v.getId().equals(id))
                .findFirst()
                .map(v -> VehiculeDto.de(v, libelles.get(v.getCategorie().getId())))
                .orElseThrow();
    }

    @PostMapping("/vehicules")
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDto ajouter(@RequestBody VehiculeDto dto) {
        Vehicule v = vehiculeMetier.ajouter(versEntite(dto, null));
        return detail(v.getId());
    }

    @PutMapping("/vehicules/{id}")
    public VehiculeDto modifier(@PathVariable Long id, @RequestBody VehiculeDto dto) {
        vehiculeMetier.modifier(versEntite(dto, id));
        return detail(id);
    }

    /** Suppression sécurisée : même règle que dans Struts (immatriculation à confirmer). */
    @DeleteMapping("/vehicules/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id, @RequestParam String confirmation) {
        vehiculeMetier.supprimer(id, confirmation);
    }

    @GetMapping("/vehicules/{id}/maintenances")
    public List<MaintenanceDto> maintenances(@PathVariable Long id) {
        return vehiculeMetier.historiqueMaintenance(id).stream()
                .map(MaintenanceDto::de)
                .collect(Collectors.toList());
    }

    @GetMapping("/vehicules/{id}/disponibilite")
    public Map<String, Object> disponibilite(@PathVariable Long id,
                                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
                                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return Map.of("vehiculeId", id, "debut", debut, "fin", fin,
                "disponible", vehiculeMetier.estDisponible(id, debut, fin));
    }

    /** Même photo que dans l'application Struts (même dossier sur le disque). */
    @GetMapping("/vehicules/{id}/photo")
    public ResponseEntity<Resource> photo(@PathVariable Long id) {
        File f = vehiculeMetier.fichierPhoto(id);
        if (f == null || f.getName().equals("vehicule-46-1797781364400.png")) {
            Vehicule v = vehiculeMetier.trouver(id);
            String cle = (v.getMarque() + " " + v.getModele()).trim()
                    .toLowerCase(java.util.Locale.ROOT).replace(' ', '-');
            if (cle.equals("renault-clio-5-démo")) cle = "renault-clio-5";
            if (!cle.matches("[a-z0-9-]+")) return ResponseEntity.notFound().build();
            Resource photo = new ClassPathResource("static/catalogue/" + cle + ".jpg");
            if (!photo.exists()) return ResponseEntity.notFound().build();
            return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(photo);
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(ma.uir.awd.metier.StockagePhotos.typeMime(f.getName())))
                .body(new FileSystemResource(f));
    }

    @GetMapping("/categories")
    public Map<Long, String> categories() {
        return libellesCategories();
    }

    private Map<Long, String> libellesCategories() {
        return categorieRepository.findAll().stream()
                .collect(Collectors.toMap(Categorie::getId, Categorie::getLibelle,
                        (a, b) -> a, java.util.TreeMap::new));
    }

    private static Vehicule versEntite(VehiculeDto dto, Long id) {
        Vehicule v = new Vehicule();
        v.setId(id);
        if (dto.categorieId() != null) {
            Categorie c = new Categorie();
            c.setId(dto.categorieId());
            v.setCategorie(c);
        }
        v.setMarque(dto.marque());
        v.setModele(dto.modele());
        v.setImmatriculation(dto.immatriculation());
        v.setCarburant(dto.carburant() == null ? null : TypeCarburant.valueOf(dto.carburant()));
        v.setBoiteVitesse(dto.boite() == null ? null : TypeBoite.valueOf(dto.boite()));
        v.setNbPlaces(dto.nbPlaces());
        v.setTarifJournalier(dto.tarifJournalier());
        v.setKilometrage(dto.kilometrage());
        return v;
    }
}
