package com.taller.proye01.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvisoRequestDTO {

    private String referenciaGeografica;

    private String descripcion;

    private String telefonoContacto;

    private Double latitud;

    private Double longitud;
}