package com.taller.proye01.DTO;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComunidadInformeDTO {

    private Integer id;
    private String nombre;
    private Double distanciaMetros;
}