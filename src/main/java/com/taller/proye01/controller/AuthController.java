package com.taller.proye01.controller;

import java.util.Map;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.taller.proye01.servicio.AuthService;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import com.taller.proye01.servicio.AuthService.SesionUsuario;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public record LoginRequest(
        @NotBlank @Email String correo,
        @NotBlank String contra
    ) {
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
            authService.login(request.correo(), request.contra())
        );
    }

    @GetMapping("/me")
    public ResponseEntity<SesionUsuario> obtenerSesion(
            @AuthenticationPrincipal SesionUsuario usuario) {

        return ResponseEntity.ok(usuario);
    }
}