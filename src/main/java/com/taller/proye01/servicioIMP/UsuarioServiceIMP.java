package com.taller.proye01.servicioIMP;

import java.security.SecureRandom;
import java.sql.Timestamp;
import java.util.Collections;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.taller.proye01.DTO.CambiarPasswordDTO;
import com.taller.proye01.DTO.RestablecerPasswordDTO;
import com.taller.proye01.model.Rol;
import com.taller.proye01.model.Usuario;
import com.taller.proye01.repository.RolRepo;
import com.taller.proye01.repository.UsuarioRepo;
import com.taller.proye01.servicio.UsuarioService;

@Service
public class UsuarioServiceIMP implements UsuarioService {

    private final UsuarioRepo usuarioRepo;
    private final RolRepo rolRepo;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceIMP(
            UsuarioRepo usuarioRepo,
            RolRepo rolRepo,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepo = usuarioRepo;
        this.rolRepo = rolRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listarUsuarios() {
        return usuarioRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario buscarPorId(Integer id) {
        return usuarioRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> buscarPorNombre(String nombre) {
        return usuarioRepo.findByNombreContainingIgnoreCase(nombre);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> buscarPorCorreo(String correo) {
        return usuarioRepo.findByCorreoContainingIgnoreCase(correo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> buscarPorRol(Integer idRol) {
        return usuarioRepo.buscarPorRol(idRol);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> buscarPorEstado(Boolean activo) {
        return usuarioRepo.findByActivo(activo);
    }

    @Override
    @Transactional
    public Usuario registrarUsuario(Usuario usuario) {

        String correoNormalizado = usuario.getCorreo().trim().toLowerCase();

        if (usuarioRepo.existsByCorreoIgnoreCase(correoNormalizado)) {
            throw new RuntimeException("Ya existe un usuario registrado con ese correo electrónico");
        }

        Rol rol = rolRepo.findById(usuario.getRol().getId())
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));

        usuario.setNombre(usuario.getNombre().trim());
        usuario.setFechaCreacion(new Timestamp(System.currentTimeMillis()));
        usuario.setCorreo(correoNormalizado);
        usuario.setContra(passwordEncoder.encode(usuario.getContra()));
        usuario.setRol(rol);

        if (usuario.getActivo() == null) {
            usuario.setActivo(true);
        }

        return usuarioRepo.save(usuario);
    }

    @Override
    @Transactional
    public Usuario modificarUsuario(Integer id, Usuario usuario) {

        Usuario usuarioActual = usuarioRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String correoNormalizado = usuario.getCorreo().trim().toLowerCase();

        Usuario correoExistente = usuarioRepo.findByCorreoIgnoreCase(correoNormalizado)
                .orElse(null);

        if (correoExistente != null && !correoExistente.getId().equals(id)) {
            throw new RuntimeException("Ya existe un usuario registrado con ese correo electrónico");
        }

        Rol rol = rolRepo.findById(usuario.getRol().getId())
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));

        usuarioActual.setNombre(usuario.getNombre().trim());
        usuarioActual.setCorreo(correoNormalizado);
        usuarioActual.setRol(rol);

        if (usuario.getActivo() != null) {
            usuarioActual.setActivo(usuario.getActivo());
        }

        if (usuario.getContra() != null && !usuario.getContra().isBlank()) {
            usuarioActual.setContra(passwordEncoder.encode(usuario.getContra()));
        }

        return usuarioRepo.save(usuarioActual);
    }

    @Override
    @Transactional
    public void eliminarUsuario(Integer id) {
        Usuario usuario = usuarioRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        
        usuarioRepo.delete(usuario); // Ahora borrará en cascada las notificaciones asociadas
    }
    
    
    
    private final BCryptPasswordEncoder passwordEncoderr =
            new BCryptPasswordEncoder();

    private final SecureRandom secureRandom = new SecureRandom();

    private static final String MAYUSCULAS = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String MINUSCULAS = "abcdefghijkmnopqrstuvwxyz";
    private static final String NUMEROS = "23456789";
    private static final String SIMBOLOS = "!@#$%&*";

    private String generarPasswordSegura() {

        StringBuilder password = new StringBuilder();

        // Garantizamos al menos un carácter de cada categoría
        password.append(MAYUSCULAS.charAt(
                secureRandom.nextInt(MAYUSCULAS.length())));

        password.append(MINUSCULAS.charAt(
                secureRandom.nextInt(MINUSCULAS.length())));

        password.append(NUMEROS.charAt(
                secureRandom.nextInt(NUMEROS.length())));

        password.append(SIMBOLOS.charAt(
                secureRandom.nextInt(SIMBOLOS.length())));

        String caracteres =
                MAYUSCULAS + MINUSCULAS + NUMEROS + SIMBOLOS;

        // Completamos hasta 12 caracteres
        for (int i = 4; i < 12; i++) {

            password.append(caracteres.charAt(
                    secureRandom.nextInt(caracteres.length())));
        }

        // Mezclamos los caracteres
        List<Character> caracteresPassword = new java.util.ArrayList<>();

        for (char c : password.toString().toCharArray()) {
            caracteresPassword.add(c);
        }

        Collections.shuffle(caracteresPassword, secureRandom);

        StringBuilder passwordFinal = new StringBuilder();

        for (Character c : caracteresPassword) {
            passwordFinal.append(c);
        }

        return passwordFinal.toString();
    }
    
    @Override
    @Transactional
    public RestablecerPasswordDTO restablecerPassword(Integer id) {

        Usuario usuario = usuarioRepo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Usuario no encontrado"));

        String nuevaPassword = generarPasswordSegura();

        // Guardamos la contraseña cifrada
        usuario.setContra(passwordEncoder.encode(nuevaPassword));

        usuarioRepo.save(usuario);

        // Retornamos la contraseña temporal en texto plano
        // únicamente en esta respuesta
        return new RestablecerPasswordDTO(
                "Contraseña restablecida correctamente",
                usuario.getNombre(),
                nuevaPassword
        );
    }

    @Override
    @Transactional
    public String cambiarPassword(Integer id, CambiarPasswordDTO dto) {

        Usuario usuario = usuarioRepo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Usuario no encontrado"));

        if (dto.getPasswordActual() == null ||
            dto.getPasswordNueva() == null ||
            dto.getConfirmarPassword() == null) {

            throw new RuntimeException(
                    "Todos los campos de contraseña son obligatorios");
        }

        // Validar contraseña actual
        if (!passwordEncoder.matches(
                dto.getPasswordActual(),
                usuario.getContra())) {

            throw new RuntimeException(
                    "La contraseña actual es incorrecta");
        }

        // Validar coincidencia
        if (!dto.getPasswordNueva().equals(
                dto.getConfirmarPassword())) {

            throw new RuntimeException(
                    "Las nuevas contraseñas no coinciden");
        }

        // Validar que no sea igual a la contraseña actual
        if (passwordEncoder.matches(
                dto.getPasswordNueva(),
                usuario.getContra())) {

            throw new RuntimeException(
                    "La nueva contraseña debe ser diferente a la actual");
        }

        // Validación de seguridad mínima
        if (dto.getPasswordNueva().length() < 8) {

            throw new RuntimeException(
                    "La contraseña debe tener al menos 8 caracteres");
        }

        // Guardamos la nueva contraseña cifrada
        usuario.setContra(
                passwordEncoder.encode(dto.getPasswordNueva()));

        usuarioRepo.save(usuario);

        return "Contraseña modificada correctamente";
    }
}