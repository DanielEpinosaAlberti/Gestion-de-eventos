package daw2a.gestioneventos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GestionEventosApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionEventosApplication.class, args);
    }

}
