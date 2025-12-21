package com.MediaWeseco.Back.dtos.series;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class SerieResumenAdminDto {
    private Long id;
    private String titulo;
    private String imgPoster;
    private Boolean estaActivo;

    private String estadoSerie;
    private Integer totalTemporadas;

    private List<String> generosNombres;
}