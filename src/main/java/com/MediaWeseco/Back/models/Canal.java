package com.MediaWeseco.Back.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "canales")
@PrimaryKeyJoinColumn(name = "id")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Canal extends Contenido {

    @Column(name = "url_stream", nullable = false)
    private String urlStream;

    @Column(name = "tipo_transmision")
    private String tipoTransmision;

    private String pais;
}