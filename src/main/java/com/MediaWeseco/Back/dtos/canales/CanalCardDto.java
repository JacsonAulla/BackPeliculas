package com.MediaWeseco.Back.dtos.canales;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CanalCardDto {
    private Long id;
    private String titulo;
    private String imgPoster;
    private String slug;
}