package com.taller.proye01.servicioIMP;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.taller.proye01.model.Usuario;
import com.taller.proye01.repository.RolModuloRepo;
import com.taller.proye01.repository.UsuarioRepo;
import com.taller.proye01.security.JwtService;
import com.taller.proye01.servicio.AuthService;

@Service
public class AuthServiceIMP implements AuthService {

    private final UsuarioRepo usuarioRepo;
    private final RolModuloRepo rolModuloRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceIMP(
            UsuarioRepo usuarioRepo,
            RolModuloRepo rolModuloRepo,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.usuarioRepo = usuarioRepo;
        this.rolModuloRepo = rolModuloRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> login(String correo, String contra) {
        // Validación de campos vacíos o nulos
        if (correo == null || correo.isBlank() || contra == null || contra.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El correo y la contraseña son obligatorios"
            );
        }

        // Buscar al usuario por correo (ignorando mayúsculas/minúsculas)
        Usuario usuario = usuarioRepo
                .findByCorreoIgnoreCase(correo.trim())
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "El correo electrónico no está registrado"
                ));

        // Verificar si la contraseña coincide
        if (usuario.getContra() == null || !passwordEncoder.matches(contra, usuario.getContra())) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Contraseña incorrecta"
            );
        }

        // Construcción de la sesión y validaciones de estado/rol
        SesionUsuario sesion = construirSesion(usuario);

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("token", jwtService.generarToken(usuario.getId()));
        respuesta.put("tipo", "Bearer");
        respuesta.put("expiresIn", jwtService.getExpirationSeconds());
        respuesta.put("usuario", sesion);
        respuesta.put("mensaje", "Inicio de sesión correcto");

        return respuesta;
    }

    @Override
    @Transactional(readOnly = true)
    public SesionUsuario cargarSesion(Integer usuarioId) {
        Usuario usuario = usuarioRepo.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "La sesión no es válida"
                ));

        return construirSesion(usuario);
    }

    private SesionUsuario construirSesion(Usuario usuario) {
        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "El usuario se encuentra inactivo en el sistema"
            );
        }

        if (usuario.getRol() == null) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "El usuario no tiene un rol asignado"
            );
        }

        Integer idRol = usuario.getRol().getId();

        List<String> codigos = rolModuloRepo.listarPorRol(idRol)
                .stream()
                .map(relacion -> relacion.getModulo().getCodigo())
                .distinct()
                .sorted()
                .toList();

        return new SesionUsuario(
            usuario.getId(),
            usuario.getNombre(),
            usuario.getCorreo(),
            idRol,
            usuario.getRol().getNombre(),
            codigos
        );
    }
}