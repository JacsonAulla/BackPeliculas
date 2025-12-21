package com.MediaWeseco.Back.dtos.series;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SerieCardDto {
    private Long id;
    private String titulo;
    private String imgPoster;
    private String slug;
}