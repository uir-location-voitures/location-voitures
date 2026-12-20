package ma.uir.awd.dao;

import ma.uir.awd.model.Categorie;

public interface ICategorieDao
        extends IGenericDao<Categorie, Long> {

    /** Nombre de véhicules rattachés à la catégorie (suppression refusée si > 0). */
    long compterVehicules(Long idCategorie);
}
