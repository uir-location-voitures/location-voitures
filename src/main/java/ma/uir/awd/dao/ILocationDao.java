
package ma.uir.awd.dao;

import ma.uir.awd.model.Location;

import java.util.List;

public interface ILocationDao
        extends IGenericDao<Location, Long> {

    List<Location> findByAgent(Long idAgent);

    List<Location> findEnCours();

    Boolean existeLocationEnRetard(Long idVehicule);

    List<Location> findTerminees();
}
