package com.MediaWeseco.Back.dtos.series.temporadaCapitulo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EpisodioPlayerDto {
    private Long id;
    private String tituloEpisodio;
    private Integer numeroTemporada;
    private Integer numeroEpisodio;
    private String urlStream;
    private String imgMiniatura;
}