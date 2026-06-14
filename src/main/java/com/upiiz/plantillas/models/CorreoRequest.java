package com.upiiz.plantillas.models;

import jakarta.validation.constraints.NotBlank;

/**
 * Datos para enviar un correo (masivo o individual) a los aspirantes.
 */
public class CorreoRequest {

    @NotBlank(message = "El asunto es obligatorio")
    private String asunto;

    @NotBlank(message = "El mensaje es obligatorio")
    private String mensaje;

    public String getAsunto() {
        return asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
