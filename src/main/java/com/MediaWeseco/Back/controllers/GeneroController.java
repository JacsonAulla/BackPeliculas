package com.MediaWeseco.Back.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.MediaWeseco.Back.dtos.generos.GeneroDto;
import com.MediaWeseco.Back.service.GeneroService;

import java.util.List;

@RestController
@RequestMapping("/api/generos")
@RequiredArgsConstructor
public class GeneroController {

    private final GeneroService generoService;

    // 1. Listar (Accesible para todos los autenticados, o público según config)
    @GetMapping
    public ResponseEntity<List<GeneroDto>> listar() {
        return ResponseEntity.ok(generoService.listarGeneros());
    }

    // 2. Crear (Solo Admin)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GeneroDto> crear(@RequestBody @Valid GeneroDto dto) {
        // Retornamos 201 Created que es más correcto semánticamente
        return new ResponseEntity<>(generoService.guardarGenero(dto), HttpStatus.CREATED);
    }

    // 3. Actualizar (Solo Admin)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GeneroDto> actualizar(@PathVariable Integer id, @RequestBody @Valid GeneroDto dto) {
        return ResponseEntity.ok(generoService.actualizarGenero(id, dto));
    }

    // 4. Eliminar (Solo Admin)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        generoService.eliminarGenero(id);
        // Retornamos 204 No Content (éxito pero sin cuerpo de respuesta)
        return ResponseEntity.noContent().build();
    }
}