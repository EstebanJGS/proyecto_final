package com.upiiz.plantillas.services;

import com.upiiz.plantillas.entities.Aspirante;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Envio de correos con JavaMail (Spring Mail).
 * Si el correo no esta configurado (sin usuario/clave), no se interrumpe el flujo:
 * se registra en el log y se devuelve false.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String from;

    @Value("${app.admin.email:}")
    private String adminEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    private boolean mailHabilitado() {
        return StringUtils.hasText(from);
    }

    /**
     * Avisa al administrador que se registro un nuevo aspirante (pagina 1).
     */
    public boolean notificarNuevoRegistro(Aspirante aspirante) {
        if (!StringUtils.hasText(adminEmail)) {
            log.warn("No hay correo de administrador configurado (app.admin.email).");
            return false;
        }
        String asunto = "Nuevo registro de aspirante: " + aspirante.getNombre();
        String cuerpo = "Se ha registrado un nuevo aspirante en el sistema SiReSe.\n\n"
                + "Nombre:   " + aspirante.getNombre() + "\n"
                + "Telefono: " + aspirante.getTelefono() + "\n"
                + "Email:    " + aspirante.getEmail() + "\n"
                + "Carrera:  " + (aspirante.getCarrera() != null ? aspirante.getCarrera().getNombre() : "N/D") + "\n"
                + "Fecha:    " + aspirante.getFechaRegistro() + "\n";
        return enviarTexto(adminEmail, asunto, cuerpo);
    }

    /**
     * Correo individual a un aspirante (pagina 4-c).
     */
    public boolean enviarAAspirante(Aspirante aspirante, String asunto, String mensaje) {
        return enviarTexto(aspirante.getEmail(), asunto, mensaje);
    }

    /**
     * Correo masivo a todos los aspirantes (pagina 4-b).
     * Devuelve la cantidad de correos enviados correctamente.
     */
    public int enviarMasivo(List<Aspirante> aspirantes, String asunto, String mensaje) {
        int enviados = 0;
        for (Aspirante a : aspirantes) {
            if (enviarTexto(a.getEmail(), asunto, mensaje)) {
                enviados++;
            }
        }
        return enviados;
    }

    private boolean enviarTexto(String destino, String asunto, String mensaje) {
        if (!mailHabilitado()) {
            log.warn("Correo no configurado. Simulando envio a {} -> [{}]", destino, asunto);
            return false;
        }
        try {
            MimeMessage mime = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mime, false, "UTF-8");
            helper.setFrom(from);
            helper.setTo(destino);
            helper.setSubject(asunto);
            helper.setText(mensaje, false);
            mailSender.send(mime);
            log.info("Correo enviado a {}", destino);
            return true;
        } catch (Exception ex) {
            log.error("Error enviando correo a {}: {}", destino, ex.getMessage());
            // Reintento con SimpleMailMessage por compatibilidad
            try {
                SimpleMailMessage simple = new SimpleMailMessage();
                simple.setFrom(from);
                simple.setTo(destino);
                simple.setSubject(asunto);
                simple.setText(mensaje);
                mailSender.send(simple);
                return true;
            } catch (Exception ex2) {
                log.error("Reintento fallido a {}: {}", destino, ex2.getMessage());
                return false;
            }
        }
    }
}
