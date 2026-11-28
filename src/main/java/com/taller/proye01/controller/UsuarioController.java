package com.taller.proye01.controller;


import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.taller.proye01.model.Usuario;
import com.taller.proye01.servicio.UsuarioService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.taller.proye01.servicio.AuthService.SesionUsuario;


import org.springframework.security.core.Authentication;
import com.taller.proye01.DTO.CambiarPasswordDTO;
import com.taller.proye01.DTO.RestablecerPasswordDTO;



@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin("*")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping()
    public List<Usuario> listar() {
        return usuarioService.listarUsuarios();
    }

    

    @GetMapping("/{id}")
    public Usuario buscarPorId(
            @PathVariable Integer id) {

        return usuarioService.buscarPorId(id);
    }

    @GetMapping("/nombre/{nombre}")
    public List<Usuario> buscarPorNombre(
            @PathVariable String nombre) {

        return usuarioService.buscarPorNombre(nombre);
    }

    @GetMapping("/correo/{correo}")
    public List<Usuario> buscarPorCorreo(
            @PathVariable String correo) {

        return usuarioService.buscarPorCorreo(correo);
    }


    @GetMapping("/rol/{idRol}")
    public List<Usuario> buscarPorRol(
            @PathVariable Integer idRol) {

        return usuarioService.buscarPorRol(idRol);
    }


    @GetMapping("/estado/{activo}")
    public List<Usuario> buscarPorEstado(
            @PathVariable Boolean activo) {

        return usuarioService.buscarPorEstado(activo);
    }


    @PostMapping
    public Usuario registrarUsuario(
            @RequestBody Usuario usuario) {
        return usuarioService.registrarUsuario(usuario);
    }

  
    @PutMapping("/{id}")
    public Usuario modificarUsuario(
            @PathVariable Integer id,
            @RequestBody Usuario usuario) {
   

        return usuarioService.modificarUsuario(id, usuario);
    }

  
    
    @DeleteMapping("/{id}")
    public String eliminarUsuario( @PathVariable Integer id) {
        usuarioService.eliminarUsuario(id);
        return "Usuario eliminado correctamente";
    }
    

    @PostMapping("/{id}/restablecer-password")
    public ResponseEntity<RestablecerPasswordDTO> restablecerPassword(
            @PathVariable Integer id,
            Authentication authentication) {

        SesionUsuario sesion = obtenerSesion(authentication);

        // Solo el administrador puede restablecer contraseñas.
        if (!"ADMINISTRADOR".equalsIgnoreCase(sesion.nombreRol())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No tiene autorización para restablecer contraseñas de otros usuarios"
            );
        }

        RestablecerPasswordDTO respuesta = usuarioService.restablecerPassword(id);
        return ResponseEntity.ok(respuesta);
    }

    @PutMapping("/{id}/cambiar-password")
    public ResponseEntity<String> cambiarPassword(
            @PathVariable Integer id,
            @RequestBody CambiarPasswordDTO dto,
            Authentication authentication) {

        SesionUsuario sesion = obtenerSesion(authentication);

        // El usuario solo puede cambiar su propia contraseña.
        if (!sesion.id().equals(id)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No puedes modificar la contraseña de otro usuario"
            );
        }

        String respuesta = usuarioService.cambiarPassword(id, dto);
        return ResponseEntity.ok(respuesta);
    }
    private SesionUsuario obtenerSesion(Authentication authentication) {
        if (authentication == null ||
            !(authentication.getPrincipal() instanceof SesionUsuario)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "No se pudo identificar al usuario autenticado"
            );
        }

        return (SesionUsuario) authentication.getPrincipal();
    }
}