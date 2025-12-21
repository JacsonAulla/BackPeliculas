package com.MediaWeseco.Back.dtos.series.temporadaCapitulo;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class TemporadaDetalleDto {
    private Long id;
    private Integer numeroTemporada;
    private String titulo;
    private List<EpisodioResumenDto> episodios;
}