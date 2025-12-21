package com.MediaWeseco.Back.service;

import java.util.List;

import com.MediaWeseco.Back.dtos.canales.CanalCardDto;
import com.MediaWeseco.Back.dtos.canales.CanalGuardarDto;
import com.MediaWeseco.Back.dtos.canales.CanalPlayerDto;

public interface CanalService {

    void guardar(CanalGuardarDto dto);

    void eliminar(Long id);

    List<CanalCardDto> listarParaHome();

    CanalPlayerDto obtenerPorSlug(String slug);

    List<CanalPlayerDto> listarTodoAdmin();

    CanalGuardarDto obtenerParaEditar(Long id);

    void actualizar(Long id, CanalGuardarDto dto);

    void cambiarEstado(Long id);
}