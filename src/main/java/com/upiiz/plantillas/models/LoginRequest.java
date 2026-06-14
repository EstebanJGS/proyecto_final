package com.upiiz.plantillas.models;

/**
 * Datos enviados por AJAX desde el formulario de inicio de sesion del administrador.
 */
public class LoginRequest {

    private String usuario;
    private String password;

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
