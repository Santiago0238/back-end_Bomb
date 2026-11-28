package com.taller.proye01.model;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "alerta_aviso")
public class AlertaAviso {

    @EmbeddedId
    private AlertaAvisoPK id;

    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("idAlerta")
    @JoinColumn(
        name = "id_alerta",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_alerta_aviso_alerta")
    )
    private Alerta alerta;

    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("idAviso")
    @JoinColumn(
        name = "id_aviso",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_alerta_aviso_aviso")
    )
    private Aviso aviso;

    @Column(name = "fecha_asociacion")
    private Timestamp fechaAsociacion;
}