package com.MediaWeseco.Back.service.impl;

import com.MediaWeseco.Back.config.security.CustomUserDetails;
import com.MediaWeseco.Back.config.security.JwtService;
import com.MediaWeseco.Back.dtos.auth.AuthResponse;
import com.MediaWeseco.Back.dtos.auth.LoginEntrante;
import com.MediaWeseco.Back.dtos.auth.RegistroEntrante;
import com.MediaWeseco.Back.dtos.auth.UsuarioActualizarEntrante;
import com.MediaWeseco.Back.models.Rol;
import com.MediaWeseco.Back.models.Usuario;
import com.MediaWeseco.Back.repository.RolRepository;
import com.MediaWeseco.Back.repository.UsuarioRepository;
import com.MediaWeseco.Back.service.AuthService;

import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Override
    public AuthResponse login(LoginEntrante request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        Usuario usuario = usuarioRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String rolNombre = usuario.getRoles().stream()
                .findFirst()
                .map(Rol::getNombre)
                .orElse("ROLE_USUARIO");

        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("rol", rolNombre);

        CustomUserDetails userDetails = new CustomUserDetails(usuario);

        String token = jwtService.generateToken(extraClaims, userDetails);

        return AuthResponse.builder()
                .token(token)
                .username(usuario.getUsername())
                .rol(rolNombre)
                .build();
    }

    @Override
    public String register(RegistroEntrante request) {
        if (usuarioRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("El nombre de usuario ya está en uso.");
        }

        String nombreRol = (request.getRolNombre() != null && !request.getRolNombre().isEmpty())
                ? request.getRolNombre()
                : "ROLE_USUARIO";

        Rol rol = rolRepository.findByNombre(nombreRol)
                .orElseThrow(
                        () -> new RuntimeException("Error: El rol '" + nombreRol + "' no existe en la base de datos."));

        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setUsername(request.getUsername());

        nuevoUsuario.setPassword(passwordEncoder.encode(request.getPassword()));

        nuevoUsuario.setImagenUrl(request.getImagenUrl());
        nuevoUsuario.setEstaActivo(true); // Por defecto activo al crearse

        nuevoUsuario.getRoles().add(rol);
        usuarioRepository.save(nuevoUsuario);

        return "Usuario registrado exitosamente con el rol: " + nombreRol;
    }

    @Override
    public AuthResponse actualizarPerfil(UsuarioActualizarEntrante request, String usernameActual) {
        Usuario usuario = usuarioRepository.findByUsername(usernameActual)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (request.getUsername() != null && !request.getUsername().isBlank()) {
            if (!request.getUsername().equals(usuario.getUsername())) {
                if (usuarioRepository.existsByUsername(request.getUsername())) {
                    throw new RuntimeException("El nombre de usuario '" + request.getUsername() + "' ya está en uso.");
                }
                usuario.setUsername(request.getUsername());
            }
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        if (request.getImagenUrl() != null) {
            usuario.setImagenUrl(request.getImagenUrl());
        }

        usuarioRepository.save(usuario);
        String rolNombre = usuario.getRoles().stream()
                .findFirst()
                .map(Rol::getNombre)
                .orElse("ROLE_USUARIO");

        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("rol", rolNombre);

        CustomUserDetails userDetails = new CustomUserDetails(usuario);
        String nuevoToken = jwtService.generateToken(extraClaims, userDetails);

        return AuthResponse.builder()
                .token(nuevoToken)
                .username(usuario.getUsername())
                .rol(rolNombre)
                .build();
    }
}