package com.MediaWeseco.Back.dtos.tipoContenido;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TipoContenidoDto {
    private Integer id;
    private String nombre;
}