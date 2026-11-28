package com.taller.proye01.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertaRequestDTO {

    private Integer idUsuario;

    private Integer idComunidad;

    private String tipoIncendio;

    private String nivel;

    private String descripcion;

    private Double latitud;

    private Double longitud;
}