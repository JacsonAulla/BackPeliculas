package com.MediaWeseco.Back.service;

import java.util.List;

import com.MediaWeseco.Back.dtos.generos.GeneroDto;

public interface GeneroService {

    List<GeneroDto> listarGeneros();

    GeneroDto guardarGenero(GeneroDto dto);

    GeneroDto actualizarGenero(Integer id, GeneroDto dto);

    void eliminarGenero(Integer id);
}