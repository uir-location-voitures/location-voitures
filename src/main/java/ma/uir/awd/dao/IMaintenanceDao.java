
package ma.uir.awd.dao;

import ma.uir.awd.model.Maintenance;

import java.time.LocalDate;
import java.util.List;

public interface IMaintenanceDao
        extends IGenericDao<Maintenance, Long> {

    List<Maintenance> findByVehicule(Long idVehicule);

    Boolean existeChevauchement(
            Long idVehicule,
            LocalDate debut,
            LocalDate fin
    );
}
