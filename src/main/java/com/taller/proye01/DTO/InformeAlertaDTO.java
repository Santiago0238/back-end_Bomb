package com.taller.proye01.DTO;


import java.sql.Timestamp;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InformeAlertaDTO {

    private Integer idAlerta;

    private String tipoIncendio;

    private String nivel;

    private String estado;

    private String descripcion;

    private Timestamp fechaEmision;

    private Double latitud;

    private Double longitud;

    private ComunidadInformeDTO comunidad;

    

    private String imagenSatelital;

    private List<ZonaRiesgoInformeDTO> zonasRiesgoCercanas;
}