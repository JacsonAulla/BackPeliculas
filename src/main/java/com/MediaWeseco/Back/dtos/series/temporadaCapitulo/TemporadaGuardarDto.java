package com.MediaWeseco.Back.dtos.series.temporadaCapitulo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class TemporadaGuardarDto {
    @NotNull(message = "Debes indicar a qué serie pertenece")
    private Long serieId;

    @NotNull(message = "El número de temporada es obligatorio")
    private Integer numeroTemporada;

    private String titulo;
    private LocalDate fechaEstreno;
}