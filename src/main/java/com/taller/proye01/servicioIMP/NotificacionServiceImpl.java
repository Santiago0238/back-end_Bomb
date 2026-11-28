package com.taller.proye01.servicioIMP;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.taller.proye01.DTO.NotificacionResponseDTO;
import com.taller.proye01.model.Alerta;
import com.taller.proye01.model.Notificacion;
import com.taller.proye01.model.Usuario;
import com.taller.proye01.repository.NotificacionRepo;
import com.taller.proye01.repository.UsuarioRepo;
import com.taller.proye01.servicio.NotificacionService;

@Service
public class NotificacionServiceImpl
        implements NotificacionService {

    private final NotificacionRepo notificacionRepo;
    private final UsuarioRepo usuarioRepo;

    public NotificacionServiceImpl(
            NotificacionRepo notificacionRepo,
            UsuarioRepo usuarioRepo) {

        this.notificacionRepo = notificacionRepo;
        this.usuarioRepo = usuarioRepo;
    }

    @Override
    @Transactional
    public void notificarPublicacionAlerta(Alerta alerta) {

        if (alerta == null || alerta.getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La alerta no es válida"
            );
        }

        List<Usuario> usuariosActivos =
                usuarioRepo.findByActivoTrue();

        if (usuariosActivos.isEmpty()) {
            return;
        }

        String tipo = alerta.getTipoIncendio();

        if (tipo == null || tipo.isBlank()) {
            tipo = "Alerta de incendio";
        }

        Timestamp ahora =
                Timestamp.from(Instant.now());

        for (Usuario usuario : usuariosActivos) {

            Notificacion notificacion =
                    new Notificacion();

            notificacion.setUsuario(usuario);
            notificacion.setAlerta(alerta);

            notificacion.setTitulo(
                    "Alerta publicada"
            );

            notificacion.setMensaje(
                    "Se publicó la alerta #"
                    + alerta.getId()
                    + " - "
                    + tipo
            );

            notificacion.setLeida(false);
            notificacion.setFechaCreacion(ahora);
            notificacion.setFechaLectura(null);

            notificacionRepo.save(notificacion);
        }
    }
    @Override
    @Transactional(readOnly = true)
    public List<NotificacionResponseDTO>
            listarPorUsuario(Integer idUsuario) {

        validarUsuario(idUsuario);

        return notificacionRepo
                .findByUsuarioIdOrderByFechaCreacionDesc(
                        idUsuario
                )
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificacionResponseDTO>
            listarNoLeidas(Integer idUsuario) {

        validarUsuario(idUsuario);

        return notificacionRepo
                .findByUsuarioIdAndLeidaFalseOrderByFechaCreacionDesc(
                        idUsuario
                )
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Long contarNoLeidas(
            Integer idUsuario) {

        validarUsuario(idUsuario);

        return notificacionRepo
                .countByUsuarioIdAndLeidaFalse(
                        idUsuario
                );
    }

    @Override
    @Transactional
    public NotificacionResponseDTO marcarLeida(
            Integer id,
            Integer idUsuario) {

        validarUsuario(idUsuario);

        Notificacion notificacion =
                notificacionRepo.findById(id)
                    .orElseThrow(() ->
                        new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Notificación no encontrada"
                        )
                    );

        if (
            notificacion.getUsuario() == null ||
            !notificacion.getUsuario()
                .getId()
                .equals(idUsuario)
        ) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "La notificación no pertenece al usuario"
            );
        }

        if (!Boolean.TRUE.equals(
                notificacion.getLeida())) {

            notificacion.setLeida(true);

            notificacion.setFechaLectura(
                    Timestamp.from(Instant.now())
            );

            notificacionRepo.save(notificacion);
        }

        return convertirDTO(notificacion);
    }

    private void validarUsuario(Integer idUsuario) {

        if (idUsuario == null || idUsuario <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El usuario no es válido"
            );
        }

        if (!usuarioRepo.existsById(idUsuario)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usuario no encontrado"
            );
        }
    }

    private NotificacionResponseDTO convertirDTO(
            Notificacion notificacion) {

        return new NotificacionResponseDTO(
                notificacion.getId(),
                notificacion.getUsuario().getId(),
                notificacion.getAlerta().getId(),
                notificacion.getTitulo(),
                notificacion.getMensaje(),
                notificacion.getLeida(),
                notificacion.getFechaCreacion(),
                notificacion.getFechaLectura()
        );
    }

 
    @Override
    @Transactional
    public void eliminar(Integer id, Integer idUsuario) {

        validarUsuario(idUsuario);

        Notificacion notificacion = notificacionRepo
                .findByIdAndUsuarioId(id, idUsuario)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notificación no encontrada para este usuario"
                    )
                );

        notificacionRepo.delete(notificacion);
    }

	
    

}