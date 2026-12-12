package pe.org.mikhuywanka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Clase principal de la aplicación web con impacto social "Mikhuy Wanka".
 * Conecta comercios y mercados de Huancayo con comedores populares y ollas comunes
 * para rescatar alimentos próximos a vencer bajo arquitectura MVC segura.
 *
 * @author Angelo Jesús Quintana Rosales
 */
@SpringBootApplication
@EnableScheduling
public class MikhuyWankaApplication {

    public static void main(String[] args) {
        SpringApplication.run(MikhuyWankaApplication.class, args);
    }
}
