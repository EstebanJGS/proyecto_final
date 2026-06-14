package com.upiiz.plantillas.controllers;

import com.upiiz.plantillas.entities.Aspirante;
import com.upiiz.plantillas.models.ApiResponse;
import com.upiiz.plantillas.models.CorreoRequest;
import com.upiiz.plantillas.services.AspiranteService;
import com.upiiz.plantillas.services.ConstanciaPdfService;
import com.upiiz.plantillas.services.EmailService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * Mantenimiento de aspirantes (pagina 4): listado, correos, ver datos y constancia PDF.
 */
@RestController
@RequestMapping("/api/aspirantes")
public class AspiranteController {

    private final AspiranteService aspiranteService;
    private final EmailService emailService;
    private final ConstanciaPdfService constanciaPdfService;

    public AspiranteController(AspiranteService aspiranteService,
                              EmailService emailService,
                              ConstanciaPdfService constanciaPdfService) {
        this.aspiranteService = aspiranteService;
        this.emailService = emailService;
        this.constanciaPdfService = constanciaPdfService;
    }

    /** Listado para el DataTable. */
    @GetMapping
    public List<Aspirante> listar() {
        return aspiranteService.listar();
    }

    /** Ver todos los datos de un aspirante (pagina 4-d). */
    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable Long id) {
        return aspiranteService.buscarPorId(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404).body(ApiResponse.error("Aspirante no encontrado")));
    }

    /** Correo masivo a todos los aspirantes (pagina 4-b). */
    @PostMapping("/correo-masivo")
    public ResponseEntity<ApiResponse> correoMasivo(@Valid @RequestBody CorreoRequest request) {
        List<Aspirante> aspirantes = aspiranteService.listar();
        if (aspirantes.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("No hay aspirantes registrados"));
        }
        int enviados = emailService.enviarMasivo(aspirantes, request.getAsunto(), request.getMensaje());
        return ResponseEntity.ok(ApiResponse.ok(
                "Correo masivo procesado. Enviados: " + enviados + " de " + aspirantes.size()));
    }

    /** Correo individual a un aspirante (pagina 4-c). */
    @PostMapping("/{id}/correo")
    public ResponseEntity<ApiResponse> correoIndividual(@PathVariable Long id,
                                                        @Valid @RequestBody CorreoRequest request) {
        Optional<Aspirante> aspirante = aspiranteService.buscarPorId(id);
        if (aspirante.isEmpty()) {
            return ResponseEntity.status(404).body(ApiResponse.error("Aspirante no encontrado"));
        }
        boolean ok = emailService.enviarAAspirante(aspirante.get(), request.getAsunto(), request.getMensaje());
        return ok
                ? ResponseEntity.ok(ApiResponse.ok("Correo enviado a " + aspirante.get().getNombre()))
                : ResponseEntity.ok(ApiResponse.ok("Correo registrado (servicio de correo no configurado)"));
    }

    /** Constancia del aspirante en PDF (pagina 4-e). Se muestra embebida en el modal. */
    @GetMapping("/{id}/constancia")
    public ResponseEntity<byte[]> constancia(@PathVariable Long id) {
        Optional<Aspirante> aspirante = aspiranteService.buscarPorId(id);
        if (aspirante.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        byte[] pdf = constanciaPdfService.generar(aspirante.get());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        // "inline" para que se muestre embebida en el modal (no como descarga)
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=constancia-" + id + ".pdf");
        return ResponseEntity.ok().headers(headers).body(pdf);
    }
}
