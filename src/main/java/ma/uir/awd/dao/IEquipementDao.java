
package ma.uir.awd.dao;

import ma.uir.awd.model.Equipement;

import java.util.List;

public interface IEquipementDao
        extends IGenericDao<Equipement, Long> {

    List<Equipement> findByIds(List<Long> ids);
}
