package com.upiiz.plantillas.controllers;

import com.upiiz.plantillas.config.AuthInterceptor;
import com.upiiz.plantillas.repositories.AspiranteRepository;
import com.upiiz.plantillas.repositories.CarreraRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Sirve las vistas HTML (Thymeleaf) de la plantilla.
 */
@Controller
public class ViewController {

    private final CarreraRepository carreraRepository;
    private final AspiranteRepository aspiranteRepository;

    public ViewController(CarreraRepository carreraRepository, AspiranteRepository aspiranteRepository) {
        this.carreraRepository = carreraRepository;
        this.aspiranteRepository = aspiranteRepository;
    }

    // ===== Vistas publicas =====

    @GetMapping({"/", "/registro"})
    public String registro() {
        return "auth/register";
    }

    @GetMapping("/login")
    public String login(HttpSession session) {
        // Si ya hay sesion activa, ir directo al inicio
        if (session.getAttribute(AuthInterceptor.SESSION_KEY) != null) {
            return "redirect:/inicio";
        }
        return "auth/login";
    }

    @GetMapping("/forgot-password")
    public String forgotPassword() {
        return "auth/forgot-password";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        // Destruye las variables de sesion creadas (opcion Salir)
        session.invalidate();
        return "redirect:/login";
    }

    // ===== Vistas del administrador (protegidas por el interceptor) =====

    @GetMapping("/inicio")
    public String inicio(Model model, HttpServletRequest request) {
        agregarUsuario(model, request);
        model.addAttribute("totalAspirantes", aspiranteRepository.count());
        model.addAttribute("totalCarreras", carreraRepository.count());
        return "inicio";
    }

    @GetMapping("/carreras")
    public String carreras(Model model, HttpServletRequest request) {
        agregarUsuario(model, request);
        return "carreras";
    }

    @GetMapping("/aspirantes")
    public String aspirantes(Model model, HttpServletRequest request) {
        agregarUsuario(model, request);
        return "aspirantes";
    }

    @GetMapping("/constancias")
    public String constancias(Model model, HttpServletRequest request) {
        agregarUsuario(model, request);
        return "constancias";
    }

    private void agregarUsuario(Model model, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object nombre = session != null ? session.getAttribute("nombreUsuario") : null;
        model.addAttribute("nombreUsuario", nombre != null ? nombre : "Administrador");
    }
}
