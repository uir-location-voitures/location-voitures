package ma.uir.awd.dao;

import ma.uir.awd.model.Categorie;

public class CategorieDaoImpl
        extends GenericDaoImpl<Categorie, Long>
        implements ICategorieDao {

    @Override
    public long compterVehicules(Long idCategorie) {
        return lire(session -> session.createQuery(
                        "SELECT COUNT(v) FROM Vehicule v WHERE v.categorie.id = :id", Long.class)
                .setParameter("id", idCategorie)
                .getSingleResult(), "Erreur lors du comptage des véhicules de la catégorie.");
    }
}
