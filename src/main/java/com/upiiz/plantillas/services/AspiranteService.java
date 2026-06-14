package com.upiiz.plantillas.services;

import com.upiiz.plantillas.entities.Aspirante;
import com.upiiz.plantillas.entities.Carrera;
import com.upiiz.plantillas.models.RegistroRequest;
import com.upiiz.plantillas.repositories.AspiranteRepository;
import com.upiiz.plantillas.repositories.CarreraRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AspiranteService {

    private final AspiranteRepository aspiranteRepository;
    private final CarreraRepository carreraRepository;

    public AspiranteService(AspiranteRepository aspiranteRepository, CarreraRepository carreraRepository) {
        this.aspiranteRepository = aspiranteRepository;
        this.carreraRepository = carreraRepository;
    }

    public List<Aspirante> listar() {
        return aspiranteRepository.findAll();
    }

    public Optional<Aspirante> buscarPorId(Long id) {
        return aspiranteRepository.findById(id);
    }

    public boolean existeEmail(String email) {
        return aspiranteRepository.existsByEmailIgnoreCase(email);
    }

    /**
     * Registra un aspirante a partir del formulario publico, validando que el email
     * no se repita y generando su matricula.
     */
    public Aspirante registrar(RegistroRequest request) {
        if (aspiranteRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new IllegalStateException("El correo ya esta registrado");
        }
        Carrera carrera = carreraRepository.findById(request.getCarreraId())
                .orElseThrow(() -> new IllegalArgumentException("La carrera seleccionada no existe"));

        Aspirante aspirante = new Aspirante();
        aspirante.setNombre(request.getNombre());
        aspirante.setTelefono(request.getTelefono());
        aspirante.setEmail(request.getEmail());
        aspirante.setCarrera(carrera);
        Aspirante guardado = aspiranteRepository.save(aspirante);

        // Genera la matricula una vez que tenemos el id
        guardado.setMatricula(generarMatricula(guardado.getId()));
        return aspiranteRepository.save(guardado);
    }

    private String generarMatricula(Long id) {
        return String.format("UEC2026%04d", id);
    }
}
