package com.MediaWeseco.Back.service;

import com.MediaWeseco.Back.dtos.series.temporadaCapitulo.TemporadaGuardarDto;

public interface TemporadaService {
    void guardar(TemporadaGuardarDto dto);

    void eliminar(Long id);
}