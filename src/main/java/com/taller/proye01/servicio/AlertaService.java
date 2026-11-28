package com.taller.proye01.servicio;

import java.util.List;

import com.taller.proye01.DTO.AlertaRequestDTO;
import com.taller.proye01.model.Alerta;

public interface AlertaService {

    List<Alerta> listar();

    Alerta obtenerPorId(Integer id);

    List<Alerta> listarActivas();

    List<Alerta> listarHistorial();

    Alerta guardar(Alerta alerta);
    void eliminar(Integer id);

    Alerta actualizar(Integer id, Alerta alerta);

    Alerta guardarDesdeDTO(AlertaRequestDTO dto);

    Alerta actualizarDesdeDTO(
            Integer id,
            AlertaRequestDTO dto
    );

    Alerta cambiarEstado(
            Integer id,
            String estado
    );

    Alerta publicar(Integer id);

    Alerta cerrar(Integer id);

    List<Alerta> buscarPorSeveridad(
            String severidad
    );

    List<Alerta> buscarPorEstado(
            String estado
    );

    List<Alerta> buscarPorTexto(
            String texto
    );
}