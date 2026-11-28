package com.taller.proye01.DTO;

import java.sql.Timestamp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificacionResponseDTO {

    private Integer id;

    private Integer idUsuario;

    private Integer idAlerta;

    private String titulo;

    private String mensaje;

    private Boolean leida;

    private Timestamp fechaCreacion;

    private Timestamp fechaLectura;
}