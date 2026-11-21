package ma.uir.awd.metier;

import ma.uir.awd.dao.CategorieDaoImpl;
import ma.uir.awd.dao.EquipementDaoImpl;
import ma.uir.awd.dao.ICategorieDao;
import ma.uir.awd.dao.IEquipementDao;
import ma.uir.awd.dao.IParametresDao;
import ma.uir.awd.dao.ParametresDaoImpl;
import ma.uir.awd.model.Categorie;
import ma.uir.awd.model.Equipement;
import ma.uir.awd.model.Parametres;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class AdministrationMetierImpl implements IAdministrationMetier {

    private final IParametresDao parametresDao;
    private final ICategorieDao categorieDao;
    private final IEquipementDao equipementDao;

    public AdministrationMetierImpl() {
        this(new ParametresDaoImpl(), new CategorieDaoImpl(), new EquipementDaoImpl());
    }

    public AdministrationMetierImpl(IParametresDao parametresDao, ICategorieDao categorieDao,
                                    IEquipementDao equipementDao) {
        this.parametresDao = parametresDao;
        this.categorieDao = categorieDao;
        this.equipementDao = equipementDao;
    }

    @Override
    public Parametres parametres() {
        Parametres p = parametresDao.get();
        if (p == null) {
            throw new MetierException("Paramètres de l'agence introuvables.");
        }
        return p;
    }

    @Override
    public Parametres modifierParametres(BigDecimal tauxTva, BigDecimal tauxPenaliteRetard,
                                         Integer delaiGrace, Integer maxReservationsEnCours) {
        if (tauxTva == null || tauxTva.signum() < 0 || tauxTva.compareTo(BigDecimal.ONE) > 0) {
            throw new MetierException("Le taux de TVA doit être entre 0 et 1 (ex. 0.20).");
        }
        if (tauxPenaliteRetard == null || tauxPenaliteRetard.signum() < 0
                || tauxPenaliteRetard.compareTo(new BigDecimal("5")) > 0) {
            throw new MetierException("Le taux de pénalité doit être entre 0 et 5 (ex. 0.50).");
        }
        if (delaiGrace == null || delaiGrace < 0 || delaiGrace > 7) {
            throw new MetierException("Le délai de grâce doit être entre 0 et 7 jours.");
        }
        if (maxReservationsEnCours == null || maxReservationsEnCours < 1 || maxReservationsEnCours > 10) {
            throw new MetierException("Le nombre maximal de réservations doit être entre 1 et 10.");
        }
        return TransactionMetier.executer(() -> {
            Parametres p = parametres();
            p.setTauxTva(tauxTva);
            p.setTauxPenaliteRetard(tauxPenaliteRetard);
            p.setDelaiGrace(delaiGrace);
            p.setMaxReservationsEnCours(maxReservationsEnCours);
            return p;
        });
    }

    @Override
    public List<Categorie> categories() {
        List<Categorie> liste = categorieDao.findAll();
        liste.sort(Comparator.comparing(Categorie::getId));
        return liste;
    }

    @Override
    public Categorie ajouterCategorie(String libelle, String description) {
        if (libelle == null || libelle.isBlank()) {
            throw new MetierException("Le libellé de la catégorie est obligatoire.");
        }
        boolean existe = categorieDao.findAll().stream()
                .anyMatch(c -> c.getLibelle().equalsIgnoreCase(libelle.trim()));
        if (existe) {
            throw new MetierException("Cette catégorie existe déjà.");
        }
        Categorie c = new Categorie();
        c.setLibelle(libelle.trim());
        c.setDescription(description == null ? null : description.trim());
        return TransactionMetier.executer(() -> categorieDao.save(c));
    }

    @Override
    public List<Equipement> equipementsActifs() {
        return equipementDao.findAll().stream()
                .filter(e -> Boolean.TRUE.equals(e.getActif()))
                .sorted(Comparator.comparing(Equipement::getId))
                .collect(Collectors.toList());
    }
}
