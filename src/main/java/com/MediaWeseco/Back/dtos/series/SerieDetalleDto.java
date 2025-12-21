package com.MediaWeseco.Back.dtos.series;

import lombok.Builder;
import lombok.Data;
import java.util.List;

import com.MediaWeseco.Back.dtos.series.temporadaCapitulo.TemporadaDetalleDto;

@Data
@Builder
public class SerieDetalleDto {
    private Long id;
    private String titulo;
    private String slug;
    private String descripcion;
    private Integer anioLanzamiento;
    private String imgPoster;
    private String imgBanner;

    private String estadoSerie;
    private List<String> generosNombres;

    private List<TemporadaDetalleDto> temporadas;
}