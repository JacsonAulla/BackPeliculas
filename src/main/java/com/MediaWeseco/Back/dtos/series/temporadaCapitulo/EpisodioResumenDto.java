package com.MediaWeseco.Back.dtos.series.temporadaCapitulo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EpisodioResumenDto {
    private Long id;
    private Integer numeroEpisodio;
    private String titulo;
    private String descripcion;
    private Integer duracionMinutos;
    private String imgMiniatura;
}