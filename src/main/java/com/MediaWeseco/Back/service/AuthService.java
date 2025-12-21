package com.MediaWeseco.Back.service;

import com.MediaWeseco.Back.dtos.auth.AuthResponse;
import com.MediaWeseco.Back.dtos.auth.LoginEntrante;
import com.MediaWeseco.Back.dtos.auth.RegistroEntrante;
import com.MediaWeseco.Back.dtos.auth.UsuarioActualizarEntrante;

public interface AuthService {

    AuthResponse login(LoginEntrante request);

    String register(RegistroEntrante request);

    AuthResponse actualizarPerfil(UsuarioActualizarEntrante request, String usernameActual);
}