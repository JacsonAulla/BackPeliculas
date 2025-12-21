package com.MediaWeseco.Back.dtos.series;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SerieGuardarDto {
    @NotBlank(message = "El título es obligatorio")
    private String titulo;

    @Size(max = 2000, message = "La descripción es muy larga")
    private String descripcion;

    @Min(value = 1900, message = "El año debe ser válido")
    private Integer anioLanzamiento;

    private String imgPoster;
    private String imgBanner;

    @NotEmpty(message = "Debes asignar al menos un género")
    private Set<Integer> generoIds;

    private String estadoSerie;
}