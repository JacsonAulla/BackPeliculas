package com.MediaWeseco.Back.service;

import java.util.List;

import com.MediaWeseco.Back.dtos.peliculas.PeliculaCardDto;
import com.MediaWeseco.Back.dtos.peliculas.PeliculaDetalleDto;
import com.MediaWeseco.Back.dtos.peliculas.PeliculaGuardarDto;
import com.MediaWeseco.Back.dtos.peliculas.PeliculaPlayerDto;
import com.MediaWeseco.Back.dtos.peliculas.PeliculaResumenAdminDto;

public interface PeliculaService {

    PeliculaResumenAdminDto guardar(PeliculaGuardarDto dto);

    PeliculaResumenAdminDto actualizar(Long id, PeliculaGuardarDto dto);

    void cambiarEstado(Long id);

    List<PeliculaResumenAdminDto> listarTodoAdmin();

    void eliminar(Long id);

    List<PeliculaCardDto> listarParaHome();

    PeliculaDetalleDto obtenerDetallePorSlug(String slug);

    PeliculaPlayerDto obtenerVideoPorSlug(String slug);

    PeliculaGuardarDto obtenerParaEditar(Long id);
}