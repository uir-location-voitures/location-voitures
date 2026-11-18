
package ma.uir.awd.dao;

import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.model.Vehicule;

import java.util.List;

public interface IVehiculeDao extends IGenericDao<Vehicule, Long> {

    List<Vehicule> findByStatut(StatutVehicule statut);

    Vehicule findByIdPourMiseAJour(Long id);

    List<Vehicule> rechercher(CritereRecherche criteres);
}
