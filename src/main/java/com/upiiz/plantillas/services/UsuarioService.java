package com.upiiz.plantillas.services;

import com.upiiz.plantillas.entities.Usuario;
import com.upiiz.plantillas.repositories.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Valida las credenciales del administrador (usado por el login via AJAX).
     */
    public Optional<Usuario> autenticar(String usuario, String password) {
        if (usuario == null || password == null) {
            return Optional.empty();
        }
        return usuarioRepository.findByUsuarioAndPassword(usuario.trim(), password);
    }
}
