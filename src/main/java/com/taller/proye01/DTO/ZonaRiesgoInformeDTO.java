package com.taller.proye01.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZonaRiesgoInformeDTO {

    private Integer id;
    private String nombre;
    private String nivelRiesgo;
    private Double distanciaMetros;
}