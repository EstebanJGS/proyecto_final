package com.upiiz.plantillas.config;

import com.upiiz.plantillas.entities.Aspirante;
import com.upiiz.plantillas.entities.Carrera;
import com.upiiz.plantillas.entities.Usuario;
import com.upiiz.plantillas.repositories.AspiranteRepository;
import com.upiiz.plantillas.repositories.CarreraRepository;
import com.upiiz.plantillas.repositories.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Carga datos iniciales (administrador, carreras y aspirantes de ejemplo)
 * la primera vez que arranca la aplicacion para poder probar el sistema.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarioRepository;
    private final CarreraRepository carreraRepository;
    private final AspiranteRepository aspiranteRepository;

    public DataInitializer(UsuarioRepository usuarioRepository,
                           CarreraRepository carreraRepository,
                           AspiranteRepository aspiranteRepository) {
        this.usuarioRepository = usuarioRepository;
        this.carreraRepository = carreraRepository;
        this.aspiranteRepository = aspiranteRepository;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            usuarioRepository.save(new Usuario("admin", "admin123", "Administrador SiReSe"));
            log.info("Usuario administrador creado (admin / admin123)");
        }

        if (carreraRepository.count() == 0) {
            List<Carrera> carreras = List.of(
                    new Carrera("Sistemas Computacionales", 10, "La titulacion puede ser por Proyecto."),
                    new Carrera("Mecatronica", 10, "Carrera con enfoque en automatizacion."),
                    new Carrera("Inteligencia Artificial", 8, "Programa de reciente creacion."),
                    new Carrera("Ingenieria en Alimentos", 8, "Incluye practicas de laboratorio.")
            );
            carreraRepository.saveAll(carreras);
            log.info("Carreras de ejemplo creadas: {}", carreras.size());
        }

        if (aspiranteRepository.count() == 0) {
            List<Carrera> carreras = carreraRepository.findAll();
            if (!carreras.isEmpty()) {
                crearAspirante("Maria Garcia Lopez", "4921112233", "maria.garcia@example.com", carreras.get(0));
                crearAspirante("Juan Martinez Perez", "4922223344", "juan.martinez@example.com", carreras.get(1));
                crearAspirante("Ana Gonzalez Fernandez", "4923334455", "ana.gonzalez@example.com", carreras.get(0));
                crearAspirante("Luis Rodriguez Gomez", "4924445566", "luis.rodriguez@example.com", carreras.get(2));
                crearAspirante("Carmen Sanchez Ruiz", "4925556677", "carmen.sanchez@example.com", carreras.get(3));
                log.info("Aspirantes de ejemplo creados.");
            }
        }
    }

    private void crearAspirante(String nombre, String telefono, String email, Carrera carrera) {
        Aspirante a = new Aspirante();
        a.setNombre(nombre);
        a.setTelefono(telefono);
        a.setEmail(email);
        a.setCarrera(carrera);
        Aspirante guardado = aspiranteRepository.save(a);
        guardado.setMatricula(String.format("UEC2026%04d", guardado.getId()));
        aspiranteRepository.save(guardado);
    }
}
