package com.MediaWeseco.Back.dtos.peliculas;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class PeliculaDetalleDto {
    private Long id;
    private String titulo;
    private String slug;
    private String descripcion;
    private Integer anioLanzamiento;
    private String imgPoster;
    private String imgBanner;
    private Integer duracionMinutos;
    private List<String> generosNombres;
}