package com.MediaWeseco.Back.service;

import java.util.List;

import com.MediaWeseco.Back.dtos.tipoContenido.TipoContenidoDto;

public interface TipoContenidoService {
    List<TipoContenidoDto> listarTipos();
}