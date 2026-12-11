package mx.ipn.upiicsa.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación Spring Boot.
 *
 * <p>Al arrancar, Spring detecta y registra todos los beans del proyecto
 * (controller, service, repository) y levanta el servidor embebido.
 * Rúbrica: §5 (Spring Boot) y §9.3 (aplicación ejecutándose correctamente).</p>
 */
@SpringBootApplication
public class App {
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}
