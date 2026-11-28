package com.taller.proye01.model;

import java.sql.Timestamp;

import org.locationtech.jts.geom.Point;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "aviso")
public class Aviso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(
        name = "referencia_geografica",
        nullable = false,
        length = 150
    )
    private String referenciaGeografica;

    @Column(
        name = "descripcion",
        nullable = false,
        length = 500
    )
    private String descripcion;

    @Column(name = "telefono_contacto", length = 30)
    private String telefonoContacto;

    @Column(
        name = "ubicacion",
        columnDefinition = "geometry(Point,4326)"
    )
    @JsonIgnoreProperties({
        "envelope",
        "boundary",
        "boundaryDimension",
        "envelopeInternal",
        "factory",
        "precisionModel"
    })
    private Point ubicacion;

    @Column(name = "nivel_confianza", length = 20)
    private String nivelConfianza;

    @Column(name = "estado", length = 20)
    private String estado;

    @Column(name = "fecha_registro")
    private Timestamp fechaRegistro;
}