package com.MediaWeseco.Back.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.MediaWeseco.Back.dtos.series.temporadaCapitulo.EpisodioPlayerDto;
import com.MediaWeseco.Back.service.EpisodioService;

@RestController
@RequestMapping("/api/episodios")
@RequiredArgsConstructor
public class EpisodioPublicoController {

    private final EpisodioService episodioService;

    @GetMapping("/{id}/play")
    public ResponseEntity<EpisodioPlayerDto> verVideo(@PathVariable Long id) {
        return ResponseEntity.ok(episodioService.obtenerVideo(id));
    }
}