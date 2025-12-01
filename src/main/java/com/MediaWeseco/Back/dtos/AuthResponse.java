package com.MediaWeseco.Back.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder // ¡Importante! Esto nos deja crear objetos fácil con .builder().build()
@NoArgsConstructor // Agrega esto para evitar errores de JSON
@AllArgsConstructor // Agrega esto para que @Builder funcione feliz
public class AuthResponse {
    private String token;
    private String role;
    private String username;
    private String email;
    private String imagenUrl;
    private boolean registroCompleto; // true = Login OK, false = Faltan datos
    private String message;
}