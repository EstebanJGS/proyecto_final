package com.upiiz.plantillas.services;

import com.upiiz.plantillas.entities.Carrera;
import com.upiiz.plantillas.repositories.AspiranteRepository;
import com.upiiz.plantillas.repositories.CarreraRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CarreraService {

    private final CarreraRepository carreraRepository;
    private final AspiranteRepository aspiranteRepository;

    public CarreraService(CarreraRepository carreraRepository, AspiranteRepository aspiranteRepository) {
        this.carreraRepository = carreraRepository;
        this.aspiranteRepository = aspiranteRepository;
    }

    public List<Carrera> listar() {
        return carreraRepository.findAll();
    }

    public Optional<Carrera> buscarPorId(Long id) {
        return carreraRepository.findById(id);
    }

    public Carrera guardar(Carrera carrera) {
        return carreraRepository.save(carrera);
    }

    public Carrera actualizar(Long id, Carrera datos) {
        Carrera carrera = carreraRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("La carrera no existe"));
        carrera.setNombre(datos.getNombre());
        carrera.setSemestres(datos.getSemestres());
        carrera.setObservaciones(datos.getObservaciones());
        return carreraRepository.save(carrera);
    }

    public void eliminar(Long id) {
        if (!carreraRepository.existsById(id)) {
            throw new IllegalArgumentException("La carrera no existe");
        }
        if (aspiranteRepository.countByCarreraId(id) > 0) {
            throw new IllegalStateException("No se puede eliminar: hay aspirantes registrados en esta carrera");
        }
        carreraRepository.deleteById(id);
    }
}
