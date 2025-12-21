package com.MediaWeseco.Back.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.MediaWeseco.Back.dtos.series.SerieCardDto;
import com.MediaWeseco.Back.dtos.series.SerieDetalleDto;
import com.MediaWeseco.Back.dtos.series.SerieGuardarDto;
import com.MediaWeseco.Back.dtos.series.SerieResumenAdminDto;
import com.MediaWeseco.Back.service.SerieService;

import java.util.List;

@RestController
@RequestMapping("/api/series")
@RequiredArgsConstructor
public class SerieController {

    private final SerieService serieService;

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SerieResumenAdminDto>> listarAdmin() {
        return ResponseEntity.ok(serieService.listarTodoAdmin());
    }

    // --- NUEVO ENDPOINT PARA EDITAR ---
    @GetMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SerieGuardarDto> obtenerParaEditar(@PathVariable Long id) {
        return ResponseEntity.ok(serieService.obtenerParaEditar(id));
    }
    // ----------------------------------

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SerieResumenAdminDto> crear(@RequestBody @Valid SerieGuardarDto dto) {
        return new ResponseEntity<>(serieService.guardar(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SerieResumenAdminDto> actualizar(@PathVariable Long id,
            @RequestBody @Valid SerieGuardarDto dto) {
        return ResponseEntity.ok(serieService.actualizar(id, dto));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> cambiarEstado(@PathVariable Long id) {
        serieService.cambiarEstado(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        serieService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/home")
    public ResponseEntity<List<SerieCardDto>> listarHome() {
        return ResponseEntity.ok(serieService.listarParaHome());
    }

    @GetMapping("/{slug}")
    public ResponseEntity<SerieDetalleDto> verDetalle(@PathVariable String slug) {
        return ResponseEntity.ok(serieService.obtenerDetallePorSlug(slug));
    }
}