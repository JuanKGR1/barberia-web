package com.miapp.miapp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class CorreoService {

    private final JavaMailSender mailSender;
    private final String remitente;

    public CorreoService(JavaMailSender mailSender,
                         @Value("${app.correo.remitente}") String remitente) {
        this.mailSender = mailSender;
        this.remitente = remitente;
    }

    public void enviarPasswordTemporal(String destino, String nombre, String temporal, int minutos) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(destino);
        mensaje.setSubject("Tu contraseña temporal");
        mensaje.setText("""
                Hola %s,

                Recibimos una solicitud para restablecer tu contraseña.

                Tu contraseña temporal es: %s

                Es válida durante %d minutos. Al iniciar sesión con ella, el sistema te pedirá crear una contraseña nueva.

                Si no fuiste tú, tu contraseña anterior ya no es válida: entra con esta temporal y cámbiala por una nueva.
                """.formatted(nombre, temporal, minutos));
        mailSender.send(mensaje);
    }
}