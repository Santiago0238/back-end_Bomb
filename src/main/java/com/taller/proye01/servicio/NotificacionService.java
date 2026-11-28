package com.taller.proye01.servicio;

import java.util.List;

import com.taller.proye01.DTO.NotificacionResponseDTO;
import com.taller.proye01.model.Alerta;

public interface NotificacionService {

    void notificarPublicacionAlerta(Alerta alerta);

    List<NotificacionResponseDTO> listarPorUsuario(
            Integer idUsuario
    );
    
    void eliminar(Integer id, Integer idUsuario);

    List<NotificacionResponseDTO> listarNoLeidas(
            Integer idUsuario
    );

    Long contarNoLeidas(Integer idUsuario);

    NotificacionResponseDTO marcarLeida(
            Integer id,
            Integer idUsuario
    );

	}