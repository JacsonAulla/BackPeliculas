package com.MediaWeseco.Back.dtos.series.temporadaCapitulo;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EpisodioGuardarDto {
    @NotNull(message = "Debes indicar a qué temporada pertenece")
    private Long temporadaId;

    @NotNull(message = "El número de episodio es obligatorio")
    @Min(1)
    private Integer numeroEpisodio;

    @NotBlank(message = "El título es obligatorio")
    private String titulo;

    private String descripcion;
    private Integer duracionMinutos;

    @NotBlank(message = "La URL del video es obligatoria")
    private String urlStream;

    private String imgMiniatura;
}