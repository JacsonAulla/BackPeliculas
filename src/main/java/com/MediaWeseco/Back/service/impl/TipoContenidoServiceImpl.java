package com.MediaWeseco.Back.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.MediaWeseco.Back.dtos.tipoContenido.TipoContenidoDto;
import com.MediaWeseco.Back.repository.TipoContenidoRepository;
import com.MediaWeseco.Back.service.TipoContenidoService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TipoContenidoServiceImpl implements TipoContenidoService {

    private final TipoContenidoRepository tipoContenidoRepository;

    @Override
    public List<TipoContenidoDto> listarTipos() {
        return tipoContenidoRepository.findAll().stream()
                .map(entidad -> TipoContenidoDto.builder()
                        .id(entidad.getId())
                        .nombre(entidad.getNombre())
                        .build())
                .collect(Collectors.toList());
    }
}
