package com.MediaWeseco.Back.dtos.peliculas;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PeliculaCardDto {
    private Long id;
    private String titulo;
    private String imgPoster;
    private String slug;
}