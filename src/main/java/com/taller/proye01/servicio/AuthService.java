package com.taller.proye01.servicio;

import java.util.List;
import java.util.Map;

public interface AuthService {

    Map<String, Object> login(String correo, String contra);

    SesionUsuario cargarSesion(Integer usuarioId);

    record SesionUsuario(
        Integer id,
        String nombre,
        String correo,
        Integer idRol,
        String nombreRol,
        List<String> codigosModulos
    ) {
    }
}