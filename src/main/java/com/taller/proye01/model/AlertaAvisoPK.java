package com.taller.proye01.model;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Embeddable
@AllArgsConstructor
@NoArgsConstructor
public class AlertaAvisoPK implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "id_alerta")
    private Integer idAlerta;

    @Column(name = "id_aviso")
    private Integer idAviso;
}