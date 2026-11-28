package com.taller.proye01.config;

import org.springframework.beans.factory.annotation.Value;

import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taller.proye01.security.JWTAuthorizationFilter;
import com.taller.proye01.security.JwtService;
import com.taller.proye01.servicio.AuthService;

import jakarta.servlet.DispatcherType;

@Configuration
public class WebSecurityConfig {

	// Orígenes permitidos: ver application.properties (sig.cors.allowed-origins)
	private final List<String> origenesPermitidos;

	public WebSecurityConfig(@Value("${sig.cors.allowed-origins}") List<String> origenesPermitidos) {
		this.origenesPermitidos = List.copyOf(origenesPermitidos);
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http, JwtService jwtService, AuthService authService,
			ObjectMapper objectMapper) throws Exception {

		var jwtFilter = new JWTAuthorizationFilter(jwtService, authService, objectMapper);

		http.cors(cors -> cors.configurationSource(corsConfigurationSource())).csrf(csrf -> csrf.disable())
				.formLogin(form -> form.disable()).httpBasic(basic -> basic.disable())
				.logout(logout -> logout.disable()).requestCache(cache -> cache.disable())

				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

				.exceptionHandling(errors -> errors.authenticationEntryPoint((request, response, ex) -> {
					response.setStatus(401);
					response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
					response.setContentType(MediaType.APPLICATION_JSON_VALUE);
					response.setCharacterEncoding("UTF-8");

					objectMapper.writeValue(response.getWriter(),
							Map.of("status", 401, "mensaje", "Debe iniciar sesión"));
				}).accessDeniedHandler((request, response, ex) -> {
					response.setStatus(403);
					response.setContentType(MediaType.APPLICATION_JSON_VALUE);
					response.setCharacterEncoding("UTF-8");

					objectMapper.writeValue(response.getWriter(),
							Map.of("status", 403, "mensaje", "No tiene acceso a este módulo"));
				}))

				.authorizeHttpRequests(auth -> auth.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

						.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

						// Inicio de sesión.
						.requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()

						// Datos del usuario autenticado.
						.requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()

						.requestMatchers("/api/auth/**").denyAll()

						// Consultas necesarias para la vista pública.
						// Solo GET: registrar, editar y eliminar siguen protegidos.
						.requestMatchers(HttpMethod.GET, "/api/weather", "/api/incendios/activos", "/api/focos-calor")
						.permitAll()

						// Consultas de focos utilizadas por incendios, alertas, reportes y el
						// análisis de riesgo de zonas (focos del día elegido, NASA FIRMS).
						.requestMatchers(HttpMethod.GET, "/api/focos-calor/**")
						.hasAnyAuthority("INCENDIOS", "ALERTAS", "REPORTES", "ZONAS_RIESGO")

						// Operaciones de escritura sobre focos.
						.requestMatchers("/api/focos-calor/**").hasAuthority("INCENDIOS")

						// Catálogo compartido por capas, zonas de riesgo y el reporte de análisis de riesgo.
						.requestMatchers(HttpMethod.GET, "/api/tipos-vegetacion", "/api/tipos-vegetacion/**")
						.hasAnyAuthority("CAPAS", "ZONAS_RIESGO", "REPORTES")

						// Registro rápido de un tipo nuevo desde el formulario de zonas de riesgo.
						.requestMatchers(HttpMethod.POST, "/api/tipos-vegetacion")
						.hasAnyAuthority("CAPAS", "ZONAS_RIESGO")

						// Administración del catálogo.
						.requestMatchers("/api/tipos-vegetacion/**").hasAuthority("CAPAS")

						// Catálogo de módulos.
						.requestMatchers(HttpMethod.GET, "/api/modulos", "/api/modulos/**")
						.hasAnyAuthority("ROLES", "USUARIOS")
						
						.requestMatchers(HttpMethod.GET, "/api/meteored/**").permitAll()

						// Consulta de roles para seleccionar el rol de un usuario.
						.requestMatchers(HttpMethod.GET, "/api/roles", "/api/roles/**")
						.hasAnyAuthority("ROLES", "USUARIOS")

						// Crear, modificar y eliminar roles.
						.requestMatchers("/api/roles/**").hasAuthority("ROLES")

						// Cambio de contraseña propia: cualquier usuario autenticado.
						.requestMatchers(
						    HttpMethod.PUT,
						    "/api/usuarios/*/cambiar-password"
						).authenticated()

						// Restablecimiento: usuario autenticado.
						// El controlador verificará que sea ADMIN.
						.requestMatchers(
						    HttpMethod.POST,
						    "/api/usuarios/*/restablecer-password"
						).authenticated()

						// Todas las demás operaciones requieren el módulo USUARIOS.
						.requestMatchers("/api/usuarios/**")
						.hasAuthority("USUARIOS")

						.requestMatchers("/api/incendios/**").hasAuthority("INCENDIOS")

						.requestMatchers("/api/reportes/**").hasAuthority("REPORTES")

						.requestMatchers("/api/rutas/**").hasAuthority("RUTAS")
						.requestMatchers("/api/notificaciones/**").authenticated()

						.requestMatchers("/api/mosaicos", "/api/mosaicos/**").hasAuthority("CAPAS")

						.requestMatchers("/api/capas", "/api/capas/**").hasAuthority("CAPAS")

						.requestMatchers("/api/comunidad/**", "/api/comunidades/**").hasAuthority("COMUNIDADES")

						// Catálogo de zonas: combo en comunidades e incendios y fuente del
						// reporte de análisis de riesgo (solo lectura).
						.requestMatchers(HttpMethod.GET, "/api/zonas-riesgo", "/api/zonas-riesgo/**")
						.hasAnyAuthority("ZONAS_RIESGO", "COMUNIDADES", "INCENDIOS", "REPORTES")

						.requestMatchers("/api/zonas-riesgo/**").hasAuthority("ZONAS_RIESGO")

						// Formulario ciudadano de la vista pública (solo avisos, no alertas).
						.requestMatchers(HttpMethod.POST, "/api/avisos").permitAll()

						// Consulta de alertas para los reportes (alertas y análisis de riesgo).
						.requestMatchers(HttpMethod.GET, "/api/alertas", "/api/alertas/**")
						.hasAnyAuthority("ALERTAS", "REPORTES")

						.requestMatchers("/api/alertas/**").hasAuthority("ALERTAS")

						.requestMatchers("/api/avisos/**").hasAuthority("ALERTAS")

						.anyRequest().denyAll())

				.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();

		configuration.setAllowedOrigins(origenesPermitidos);

		configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

		configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));

		// Este diseño envía JWT en Authorization, no en cookies.
		configuration.setAllowCredentials(false);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

		source.registerCorsConfiguration("/**", configuration);

		return source;
	}
}