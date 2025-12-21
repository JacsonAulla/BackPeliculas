package com.MediaWeseco.Back.service;

import java.util.List;

import com.MediaWeseco.Back.dtos.series.SerieResumenAdminDto;
import com.MediaWeseco.Back.dtos.series.SerieCardDto;
import com.MediaWeseco.Back.dtos.series.SerieDetalleDto;
import com.MediaWeseco.Back.dtos.series.SerieGuardarDto;

public interface SerieService {

    SerieResumenAdminDto guardar(SerieGuardarDto dto);

    SerieResumenAdminDto actualizar(Long id, SerieGuardarDto dto);

    void cambiarEstado(Long id);

    List<SerieResumenAdminDto> listarTodoAdmin();

    void eliminar(Long id);

    List<SerieCardDto> listarParaHome();

    SerieDetalleDto obtenerDetallePorSlug(String slug);

    SerieGuardarDto obtenerParaEditar(Long id);

    SerieDetalleDto obtenerContenidoPorId(Long id);
}