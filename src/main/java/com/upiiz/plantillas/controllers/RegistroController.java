package com.upiiz.plantillas.controllers;

import com.upiiz.plantillas.entities.Aspirante;
import com.upiiz.plantillas.entities.Carrera;
import com.upiiz.plantillas.models.ApiResponse;
import com.upiiz.plantillas.models.RegistroRequest;
import com.upiiz.plantillas.services.AspiranteService;
import com.upiiz.plantillas.services.CarreraService;
import com.upiiz.plantillas.services.EmailService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Endpoints publicos del formulario de registro de aspirantes (pagina 1).
 */
@RestController
@RequestMapping("/api/registro")
public class RegistroController {

    private final AspiranteService aspiranteService;
    private final CarreraService carreraService;
    private final EmailService emailService;

    public RegistroController(AspiranteService aspiranteService,
                              CarreraService carreraService,
                              EmailService emailService) {
        this.aspiranteService = aspiranteService;
        this.carreraService = carreraService;
        this.emailService = emailService;
    }

    /** Lista de carreras para el combo "Selecciona una carrera". */
    @GetMapping("/carreras")
    public List<Carrera> carreras() {
        return carreraService.listar();
    }

    /** Validacion AJAX de email no repetido. */
    @GetMapping("/check-email")
    public Map<String, Boolean> checkEmail(@RequestParam String email) {
        return Map.of("existe", aspiranteService.existeEmail(email));
    }

    /** Alta del aspirante: valida email unico y avisa al administrador por correo. */
    @PostMapping
    public ResponseEntity<ApiResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        try {
            Aspirante aspirante = aspiranteService.registrar(request);
            boolean correo = emailService.notificarNuevoRegistro(aspirante);
            String msg = "Registro exitoso. Pronto recibiras informacion."
                    + (correo ? "" : " (Aviso al administrador pendiente: correo no configurado)");
            return ResponseEntity.ok(ApiResponse.ok(msg, aspirante));
        } catch (IllegalStateException e) {
            // Email duplicado
            return ResponseEntity.status(409).body(ApiResponse.error(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
