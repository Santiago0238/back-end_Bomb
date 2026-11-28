package com.taller.proye01.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.taller.proye01.DTO.NotificacionResponseDTO;
import com.taller.proye01.servicio.AuthService.SesionUsuario;
import com.taller.proye01.servicio.NotificacionService;

// El usuario se obtiene siempre del token de sesión (JWT), nunca de un
// parámetro de la petición: así nadie puede consultar notificaciones ajenas.
@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final NotificacionService notificacionService;

    public NotificacionController(
            NotificacionService notificacionService) {

        this.notificacionService =
                notificacionService;
    }

    @GetMapping
    public ResponseEntity<List<NotificacionResponseDTO>> listar(
            @AuthenticationPrincipal SesionUsuario sesion) {

        return ResponseEntity.ok(
                notificacionService.listarPorUsuario(idSesion(sesion))
        );
    }

    @GetMapping("/no-leidas")
    public ResponseEntity<List<NotificacionResponseDTO>> listarNoLeidas(
            @AuthenticationPrincipal SesionUsuario sesion) {

        return ResponseEntity.ok(
                notificacionService.listarNoLeidas(idSesion(sesion))
        );
    }

    @GetMapping("/contador")
    public ResponseEntity<Map<String, Long>> contarNoLeidas(
            @AuthenticationPrincipal SesionUsuario sesion) {

        Long cantidad = notificacionService.contarNoLeidas(idSesion(sesion));

        return ResponseEntity.ok(Map.of("noLeidas", cantidad));
    }

    @PutMapping("/{id}/leer")
    public ResponseEntity<NotificacionResponseDTO> marcarLeida(
            @PathVariable Integer id,
            @AuthenticationPrincipal SesionUsuario sesion) {

        return ResponseEntity.ok(
                notificacionService.marcarLeida(id, idSesion(sesion))
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Integer id,
            @AuthenticationPrincipal SesionUsuario sesion) {

        notificacionService.eliminar(id, idSesion(sesion));

        return ResponseEntity.noContent().build();
    }

    private Integer idSesion(SesionUsuario sesion) {
        if (sesion == null || sesion.id() == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Debe iniciar sesión"
            );
        }
        return sesion.id();
    }
}
