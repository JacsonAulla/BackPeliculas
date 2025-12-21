package com.MediaWeseco.Back.controllers;

import com.MediaWeseco.Back.dtos.tipoContenido.TipoContenidoDto;
import com.MediaWeseco.Back.service.TipoContenidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tipos-contenido")
@RequiredArgsConstructor
public class TipoContenidoController {

    private final TipoContenidoService tipoContenidoService;

    @GetMapping
    public ResponseEntity<List<TipoContenidoDto>> listarTipos() {
        return ResponseEntity.ok(tipoContenidoService.listarTipos());
    }
}