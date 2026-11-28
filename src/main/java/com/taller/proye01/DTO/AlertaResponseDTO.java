package com.taller.proye01.DTO;

import java.sql.Timestamp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertaResponseDTO {

    private Integer id;

    private UsuarioAlertaDTO usuario;

    private ComunidadAlertaDTO comunidad;

    private String tipoIncendio;

    private String nivel;

    private String estado;

    private String descripcion;

    private Timestamp fechaEmision;

    private Timestamp fechaActualizacion;

    private Timestamp fechaPublicacion;

    private Timestamp fechaCierre;

    private Double latitud;

    private Double longitud;
}