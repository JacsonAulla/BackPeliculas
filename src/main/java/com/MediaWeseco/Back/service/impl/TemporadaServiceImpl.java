package com.MediaWeseco.Back.service.impl;

import com.MediaWeseco.Back.dtos.series.temporadaCapitulo.TemporadaGuardarDto;
import com.MediaWeseco.Back.models.Serie;
import com.MediaWeseco.Back.models.Temporada;
import com.MediaWeseco.Back.repository.SerieRepository;
import com.MediaWeseco.Back.repository.TemporadaRepository;
import com.MediaWeseco.Back.service.TemporadaService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TemporadaServiceImpl implements TemporadaService {

    private final TemporadaRepository temporadaRepository;
    private final SerieRepository serieRepository;

    @Override
    public void guardar(TemporadaGuardarDto dto) {
        Serie serie = serieRepository.findById(dto.getSerieId())
                .orElseThrow(() -> new RuntimeException("Serie no encontrada"));

        if (temporadaRepository.existsBySerieIdAndNumeroTemporada(dto.getSerieId(), dto.getNumeroTemporada())) {
            throw new RuntimeException("La temporada " + dto.getNumeroTemporada() + " ya existe en esta serie.");
        }

        Temporada t = new Temporada();
        t.setSerie(serie);
        t.setNumeroTemporada(dto.getNumeroTemporada());
        t.setTitulo(dto.getTitulo());
        t.setFechaEstreno(dto.getFechaEstreno());

        temporadaRepository.save(t);
    }

    @Override
    public void eliminar(Long id) {
        temporadaRepository.deleteById(id);
    }
}