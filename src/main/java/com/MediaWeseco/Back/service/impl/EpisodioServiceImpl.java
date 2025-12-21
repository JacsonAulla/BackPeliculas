package com.MediaWeseco.Back.service.impl;

import com.MediaWeseco.Back.dtos.series.temporadaCapitulo.EpisodioGuardarDto;
import com.MediaWeseco.Back.dtos.series.temporadaCapitulo.EpisodioPlayerDto;
import com.MediaWeseco.Back.models.Episodio;
import com.MediaWeseco.Back.models.Temporada;
import com.MediaWeseco.Back.repository.EpisodioRepository;
import com.MediaWeseco.Back.repository.TemporadaRepository;
import com.MediaWeseco.Back.service.EpisodioService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EpisodioServiceImpl implements EpisodioService {

    private final EpisodioRepository episodioRepository;
    private final TemporadaRepository temporadaRepository;

    @Override
    public void guardar(EpisodioGuardarDto dto) {

        Temporada temporada = temporadaRepository.findById(dto.getTemporadaId())
                .orElseThrow(() -> new RuntimeException("Temporada no encontrada"));

        if (episodioRepository.existsByTemporadaIdAndNumeroEpisodio(dto.getTemporadaId(), dto.getNumeroEpisodio())) {
            throw new RuntimeException("El episodio " + dto.getNumeroEpisodio() + " ya existe en esta temporada.");
        }

        Episodio e = new Episodio();
        e.setTemporada(temporada);
        e.setNumeroEpisodio(dto.getNumeroEpisodio());
        e.setTitulo(dto.getTitulo());
        e.setDescripcion(dto.getDescripcion());
        e.setDuracionMinutos(dto.getDuracionMinutos());
        e.setUrlStream(dto.getUrlStream());
        e.setImgMiniatura(dto.getImgMiniatura());

        episodioRepository.save(e);
    }

    @Override
    public void eliminar(Long id) {
        episodioRepository.deleteById(id);
    }

    @Override
    public EpisodioPlayerDto obtenerVideo(Long episodioId) {
        Episodio e = episodioRepository.findById(episodioId)
                .orElseThrow(() -> new RuntimeException("Episodio no encontrado"));

        return EpisodioPlayerDto.builder()
                .id(e.getId())
                .tituloEpisodio(e.getTitulo())
                .numeroTemporada(e.getTemporada().getNumeroTemporada())
                .numeroEpisodio(e.getNumeroEpisodio())
                .urlStream(e.getUrlStream())
                .imgMiniatura(e.getImgMiniatura())
                .build();
    }
}