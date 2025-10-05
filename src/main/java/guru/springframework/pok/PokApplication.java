package guru.springframework.pok;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"guru.springframework.pok", "Controller", "Service", "Repository", "Security", "Entities", "DTO"})
@EnableJpaRepositories(basePackages = {"Repository"})
@EntityScan(basePackages = {"Entities"})
public class PokApplication {

    public static void main(String[] args) {
        SpringApplication.run(PokApplication.class, args);
    }

}
