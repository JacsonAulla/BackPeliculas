package com.MediaWeseco.Back.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.MediaWeseco.Back.dtos.peliculas.PeliculaCardDto;
import com.MediaWeseco.Back.dtos.peliculas.PeliculaDetalleDto;
import com.MediaWeseco.Back.dtos.peliculas.PeliculaGuardarDto;
import com.MediaWeseco.Back.dtos.peliculas.PeliculaPlayerDto;
import com.MediaWeseco.Back.dtos.peliculas.PeliculaResumenAdminDto;
import com.MediaWeseco.Back.service.PeliculaService;

import java.util.List;

@RestController
@RequestMapping("/api/peliculas")
@RequiredArgsConstructor
public class PeliculaController {

    private final PeliculaService peliculaService;

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PeliculaResumenAdminDto>> listarParaAdmin() {
        return ResponseEntity.ok(peliculaService.listarTodoAdmin());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PeliculaResumenAdminDto> crear(@RequestBody @Valid PeliculaGuardarDto dto) {
        return new ResponseEntity<>(peliculaService.guardar(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PeliculaResumenAdminDto> actualizar(
            @PathVariable Long id,
            @RequestBody @Valid PeliculaGuardarDto dto) {
        return ResponseEntity.ok(peliculaService.actualizar(id, dto));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> cambiarEstado(@PathVariable Long id) {
        peliculaService.cambiarEstado(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        peliculaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/home")
    public ResponseEntity<List<PeliculaCardDto>> listarHome() {
        return ResponseEntity.ok(peliculaService.listarParaHome());
    }

    @GetMapping("/{slug}")
    public ResponseEntity<PeliculaDetalleDto> verDetalle(@PathVariable String slug) {
        return ResponseEntity.ok(peliculaService.obtenerDetallePorSlug(slug));
    }

    @GetMapping("/{slug}/play")
    public ResponseEntity<PeliculaPlayerDto> verVideo(@PathVariable String slug) {
        return ResponseEntity.ok(peliculaService.obtenerVideoPorSlug(slug));
    }

    @GetMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PeliculaGuardarDto> obtenerParaEditar(@PathVariable Long id) {
        return ResponseEntity.ok(peliculaService.obtenerParaEditar(id));
    }
}