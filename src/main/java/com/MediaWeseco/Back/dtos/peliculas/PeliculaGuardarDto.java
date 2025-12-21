package com.MediaWeseco.Back.dtos.peliculas;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PeliculaGuardarDto {

    @NotBlank(message = "El título es obligatorio")
    private String titulo;

    @Size(max = 2000)
    private String descripcion;

    @Min(1900)
    private Integer anioLanzamiento;

    private String imgPoster;
    private String imgBanner;

    @NotEmpty(message = "Debes seleccionar al menos un género")
    private Set<Integer> generoIds;

    @Min(1)
    private Integer duracionMinutos;

    @NotBlank(message = "La URL del video es obligatoria")
    private String urlStream;

    private String formatoStream;
}