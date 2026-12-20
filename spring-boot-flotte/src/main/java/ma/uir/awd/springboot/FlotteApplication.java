package ma.uir.awd.springboot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Point d'entrée du module « gestion de la flotte » en Spring Boot.
 * Les entités viennent du projet principal (ma.uir.awd.model) : même mapping, même base.
 */
@SpringBootApplication
@EntityScan("ma.uir.awd.model")
@EnableJpaRepositories("ma.uir.awd.springboot.repository")
public class FlotteApplication {

    public static void main(String[] args) {
        SpringApplication.run(FlotteApplication.class, args);
    }
}
