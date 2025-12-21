package com.MediaWeseco.Back.dtos.canales;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.Set;

@Data
public class CanalGuardarDto {
    @NotBlank(message = "El nombre del canal es obligatorio")
    private String titulo;
    private String descripcion;
    private String imgPoster;
    private String imgBanner;

    @NotEmpty(message = "Elige al menos un género (ej: Noticias, Deportes)")
    private Set<Integer> generoIds;

    @NotBlank(message = "La URL es obligatoria")
    private String urlStream;

    private String tipoTransmision;
    private String pais;
}