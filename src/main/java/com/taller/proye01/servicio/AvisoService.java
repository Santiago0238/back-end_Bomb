package com.taller.proye01.servicio;

import java.util.List;

import com.taller.proye01.DTO.AvisoRequestDTO;
import com.taller.proye01.DTO.AvisoResponseDTO;

public interface AvisoService {

    List<AvisoResponseDTO> listar();

    AvisoResponseDTO obtenerPorId(Integer id);

    AvisoResponseDTO guardar(AvisoRequestDTO dto);
    void eliminar(Integer dto);

    AvisoResponseDTO cambiarEstado(Integer id, String estado);

    AvisoResponseDTO cambiarConfianza(
            Integer id,
            String nivelConfianza
    );

    List<AvisoResponseDTO> buscarPorEstado(String estado);
}