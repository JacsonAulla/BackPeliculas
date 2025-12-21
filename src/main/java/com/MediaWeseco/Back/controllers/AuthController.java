package com.MediaWeseco.Back.controllers;

import com.MediaWeseco.Back.dtos.auth.AuthResponse;
import com.MediaWeseco.Back.dtos.auth.LoginEntrante;
import com.MediaWeseco.Back.dtos.auth.RegistroEntrante;
import com.MediaWeseco.Back.dtos.auth.UsuarioActualizarEntrante;
import com.MediaWeseco.Back.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid LoginEntrante request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> register(@RequestBody @Valid RegistroEntrante request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PutMapping("/update")
    public ResponseEntity<AuthResponse> actualizarPerfil(
            @RequestBody @Valid UsuarioActualizarEntrante request,
            Principal principal) {
        return ResponseEntity.ok(authService.actualizarPerfil(request, principal.getName()));
    }
}