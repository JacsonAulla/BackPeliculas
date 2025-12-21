package com.MediaWeseco.Back.service;

import com.MediaWeseco.Back.dtos.series.temporadaCapitulo.EpisodioGuardarDto;
import com.MediaWeseco.Back.dtos.series.temporadaCapitulo.EpisodioPlayerDto;

public interface EpisodioService {
    void guardar(EpisodioGuardarDto dto);

    void eliminar(Long id);

    EpisodioPlayerDto obtenerVideo(Long episodioId);
}