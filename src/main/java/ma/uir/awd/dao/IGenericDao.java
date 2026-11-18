
package ma.uir.awd.dao;

import java.util.List;

public interface IGenericDao<T, ID> {

    // Insert a new entity into the database
    T save(T entity);

    // Update an existing entity
    T update(T entity);

    // Delete an entity using its ID
    void delete(ID id);

    // Find an entity using its ID
    T findById(ID id);

    // Retrieve all entities
    List<T> findAll();
}
