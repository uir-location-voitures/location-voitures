package ma.uir.awd.springboot.repository;

import ma.uir.awd.model.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {
}
