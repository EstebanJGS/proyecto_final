package com.upiiz.plantillas.controllers;

import com.upiiz.plantillas.entities.Carrera;
import com.upiiz.plantillas.models.ApiResponse;
import com.upiiz.plantillas.services.CarreraService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CRUD de Carreras consumido por AJAX + DataTable (pagina 3).
 */
@RestController
@RequestMapping("/api/carreras")
public class CarreraController {

    private final CarreraService carreraService;

    public CarreraController(CarreraService carreraService) {
        this.carreraService = carreraService;
    }

    @GetMapping
    public List<Carrera> listar() {
        return carreraService.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable Long id) {
        return carreraService.buscarPorId(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404).body(ApiResponse.error("Carrera no encontrada")));
    }

    @PostMapping
    public ResponseEntity<ApiResponse> crear(@Valid @RequestBody Carrera carrera) {
        Carrera guardada = carreraService.guardar(carrera);
        return ResponseEntity.ok(ApiResponse.ok("Carrera registrada correctamente", guardada));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> actualizar(@PathVariable Long id, @Valid @RequestBody Carrera carrera) {
        try {
            Carrera actualizada = carreraService.actualizar(id, carrera);
            return ResponseEntity.ok(ApiResponse.ok("Carrera actualizada correctamente", actualizada));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> eliminar(@PathVariable Long id) {
        try {
            carreraService.eliminar(id);
            return ResponseEntity.ok(ApiResponse.ok("Carrera eliminada correctamente"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(ApiResponse.error(e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(409).body(ApiResponse.error(e.getMessage()));
        }
    }
}
