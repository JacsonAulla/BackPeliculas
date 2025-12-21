package com.MediaWeseco.Back.dtos.peliculas;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class PeliculaResumenAdminDto {
    private Long id;
    private String titulo;
    private String imgPoster;
    private Boolean estaActivo;
    private Integer duracionMinutos;

    private List<String> generosNombres;
}