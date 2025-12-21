package com.MediaWeseco.Back.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.MediaWeseco.Back.dtos.canales.CanalCardDto;
import com.MediaWeseco.Back.dtos.canales.CanalGuardarDto;
import com.MediaWeseco.Back.dtos.canales.CanalPlayerDto;
import com.MediaWeseco.Back.service.CanalService;

import java.util.List;

@RestController
@RequestMapping("/api/canales")
@RequiredArgsConstructor
public class CanalController {

    private final CanalService canalService;

    // --- ADMIN ---
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> crear(@RequestBody @Valid CanalGuardarDto dto) {
        canalService.guardar(dto);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        canalService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CanalPlayerDto>> listarAdmin() {
        return ResponseEntity.ok(canalService.listarTodoAdmin());
    }

    @GetMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CanalGuardarDto> obtenerParaEditar(@PathVariable Long id) {
        return ResponseEntity.ok(canalService.obtenerParaEditar(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> actualizar(@PathVariable Long id, @RequestBody @Valid CanalGuardarDto dto) {
        canalService.actualizar(id, dto);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> cambiarEstado(@PathVariable Long id) {
        canalService.cambiarEstado(id);
        return ResponseEntity.noContent().build();
    }

    // --- PÚBLICO (Con Token) ---
    @GetMapping("/home")
    public ResponseEntity<List<CanalCardDto>> listarHome() {
        return ResponseEntity.ok(canalService.listarParaHome());
    }

    @GetMapping("/{slug}")
    public ResponseEntity<CanalPlayerDto> verCanal(@PathVariable String slug) {
        return ResponseEntity.ok(canalService.obtenerPorSlug(slug));
    }
}