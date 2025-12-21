package com.MediaWeseco.Back.controllers;

import com.MediaWeseco.Back.dtos.series.SerieDetalleDto;
import com.MediaWeseco.Back.dtos.series.temporadaCapitulo.EpisodioGuardarDto;
import com.MediaWeseco.Back.dtos.series.temporadaCapitulo.TemporadaGuardarDto;
import com.MediaWeseco.Back.service.EpisodioService;
import com.MediaWeseco.Back.service.SerieService; // <--- Nuevo Import
import com.MediaWeseco.Back.service.TemporadaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin-series")
@RequiredArgsConstructor
public class AdminSeriesController {

    private final TemporadaService temporadaService;
    private final EpisodioService episodioService;
    private final SerieService serieService; // <--- Inyectamos esto para consultar la serie completa

    // --- NUEVO: Endpoint para ver el árbol completo (Serie -> Temps -> Episodios)
    // ---
    @GetMapping("/{id}/full")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SerieDetalleDto> verContenidoCompleto(@PathVariable Long id) {
        return ResponseEntity.ok(serieService.obtenerContenidoPorId(id));
    }

    // --- TUS ENDPOINTS ORIGINALES (Siguen igual) ---

    @PostMapping("/temporadas")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> crearTemporada(@RequestBody @Valid TemporadaGuardarDto dto) {
        temporadaService.guardar(dto);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @DeleteMapping("/temporadas/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminarTemporada(@PathVariable Long id) {
        temporadaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/episodios")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> crearEpisodio(@RequestBody @Valid EpisodioGuardarDto dto) {
        episodioService.guardar(dto);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @DeleteMapping("/episodios/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminarEpisodio(@PathVariable Long id) {
        episodioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}