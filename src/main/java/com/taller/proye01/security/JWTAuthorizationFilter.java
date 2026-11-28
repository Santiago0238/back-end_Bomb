package com.taller.proye01.security;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taller.proye01.servicio.AuthService;
import com.taller.proye01.servicio.AuthService.SesionUsuario;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JWTAuthorizationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final AuthService authService;
    private final ObjectMapper objectMapper;

    public JWTAuthorizationFilter(
            JwtService jwtService,
            AuthService authService,
            ObjectMapper objectMapper) {

        this.jwtService = jwtService;
        this.authService = authService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return "OPTIONS".equalsIgnoreCase(request.getMethod())
                || (
                    "POST".equalsIgnoreCase(request.getMethod())
                    && "/api/auth/login".equals(request.getServletPath())
                );
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (header == null) {
            chain.doFilter(request, response);
            return;
        }

        if (!header.regionMatches(true, 0, "Bearer ", 0, 7)) {
            responderUnauthorized(response);
            return;
        }

        String token = header.substring(7).trim();

        try {
            Integer usuarioId = jwtService.obtenerUsuarioId(token);
            SesionUsuario usuario = authService.cargarSesion(usuarioId);

            List<SimpleGrantedAuthority> authorities =
                    usuario.codigosModulos()
                        .stream()
                        .map(SimpleGrantedAuthority::new)
                        .toList();

            var authentication =
                    new UsernamePasswordAuthenticationToken(
                        usuario,
                        null,
                        authorities
                    );

            var context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);

        } catch (JwtException | IllegalArgumentException ex) {
            responderUnauthorized(response);
            return;

        } catch (ResponseStatusException ex) {
            if (ex.getStatusCode().value() != 401) {
                throw ex;
            }

            responderUnauthorized(response);
            return;
        }

        // Fuera del try: no confundir errores del controlador
        // con errores de validación del token.
        chain.doFilter(request, response);
    }

    private void responderUnauthorized(
            HttpServletResponse response) throws IOException {

        SecurityContextHolder.clearContext();

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(
            response.getWriter(),
            Map.of(
                "status", 401,
                "mensaje", "Token inválido, vencido o sesión no válida"
            )
        );
    }
}