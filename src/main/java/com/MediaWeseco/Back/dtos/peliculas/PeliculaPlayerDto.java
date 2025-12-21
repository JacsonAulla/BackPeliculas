package com.MediaWeseco.Back.dtos.peliculas;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PeliculaPlayerDto {
    private Long id;
    private String titulo;
    private String slug;
    private String urlStream;
    private String formatoStream;
    private String imgPoster;
}