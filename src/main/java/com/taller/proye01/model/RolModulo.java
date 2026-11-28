package com.taller.proye01.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "rol_modulo")
public class RolModulo {

    @EmbeddedId
    private RolModuloPK id;

    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("idRol")
    @JoinColumn(
        name = "id_rol",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_rol_modulo_rol")
    )
    private Rol rol;

    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("idModulo")
    @JoinColumn(
        name = "id_modulo",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_rol_modulo_modulo")
    )
    private Modulo modulo;
}