package com.MediaWeseco.Back.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "episodios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Episodio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_episodio", nullable = false)
    private Integer numeroEpisodio;

    @Column(nullable = false)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "duracion_minutos")
    private Integer duracionMinutos;

    @Column(name = "url_stream", nullable = false)
    private String urlStream;

    @Column(name = "img_miniatura")
    private String imgMiniatura;

    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "temporada_id", nullable = false)
    private Temporada temporada;
}