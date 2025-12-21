package com.MediaWeseco.Back.dtos.canales;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class CanalPlayerDto {
    private Long id;
    private String titulo;
    private String slug;
    private String descripcion;
    private String urlStream;
    private String tipoTransmision;
    private String pais;
    private List<String> generosNombres;
    private Boolean estaActivo;
}