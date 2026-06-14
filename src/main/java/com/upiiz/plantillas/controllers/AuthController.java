package com.upiiz.plantillas.controllers;

import com.upiiz.plantillas.config.AuthInterceptor;
import com.upiiz.plantillas.entities.Usuario;
import com.upiiz.plantillas.models.ApiResponse;
import com.upiiz.plantillas.models.LoginRequest;
import com.upiiz.plantillas.services.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * Login del administrador validado por AJAX (pagina 2).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestBody LoginRequest request, HttpSession session) {
        Optional<Usuario> usuario = usuarioService.autenticar(request.getUsuario(), request.getPassword());
        if (usuario.isPresent()) {
            session.setAttribute(AuthInterceptor.SESSION_KEY, usuario.get().getUsuario());
            session.setAttribute("nombreUsuario", usuario.get().getNombre());
            return ResponseEntity.ok(ApiResponse.ok("Credenciales correctas"));
        }
        return ResponseEntity.status(401).body(ApiResponse.error("Usuario o contrasena incorrectos"));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(HttpSession session) {
        // Destruye las variables de sesion (opcion Salir)
        session.invalidate();
        return ResponseEntity.ok(ApiResponse.ok("Sesion cerrada"));
    }
}
