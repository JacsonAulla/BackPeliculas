package com.MediaWeseco.Back.dtos.auth;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UsuarioActualizarEntrante {

    @Size(min = 3, max = 50, message = "El username debe tener entre 3 y 50 caracteres")
    private String username;

    @Size(min = 6, message = "Si vas a cambiar la contraseña, debe tener al menos 6 caracteres")
    private String password;

    private String imagenUrl;
}