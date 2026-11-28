
package com.taller.proye01.controller;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.taller.proye01.servicio.RutaService;

@RestController
@RequestMapping("/api/rutas/seguimiento")
@CrossOrigin(origins = "*")
public class SeguimientoRutaController {

    private final RutaService rutaService;

    public SeguimientoRutaController(RutaService rutaService) {
        this.rutaService = rutaService;
    }

   
    @PostMapping(
        value = "/importar-kml",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<Map<String, Object>> importarSeguimientoKml(
            @RequestParam("archivo") MultipartFile archivo,
            @RequestParam("usuarioId") Integer usuarioId,
            @RequestParam(value = "nombre", required = false) String nombre,
            @RequestParam(value = "descripcion", required = false) String descripcion
    ) {

        try {

            if (archivo == null || archivo.isEmpty()) {
                return ResponseEntity.badRequest().body(
                    Map.of("error", "El archivo KML está vacío")
                );
            }

            if (usuarioId == null || usuarioId <= 0) {
                return ResponseEntity.badRequest().body(
                    Map.of("error", "El usuario es obligatorio")
                );
            }

            String nombreArchivo = archivo.getOriginalFilename();

            if (nombreArchivo == null ||
                !nombreArchivo.toLowerCase().endsWith(".kml")) {

                return ResponseEntity.badRequest().body(
                    Map.of("error", "El archivo debe tener extensión KML")
                );
            }

            if (archivo.getSize() > 50L * 1024L * 1024L) {
                return ResponseEntity.badRequest().body(
                    Map.of("error", "El archivo supera el límite de 50 MB")
                );
            }

            String nombreRuta = nombre;

            if (nombreRuta == null || nombreRuta.isBlank()) {
                nombreRuta = "Seguimiento GPS";
            }

            String descripcionRuta = descripcion;

            if (descripcionRuta == null || descripcionRuta.isBlank()) {
                descripcionRuta =
                    "Ruta registrada mediante seguimiento GPS móvil";
            }

            Map<String, Object> resultado =
                rutaService.registrarRutaDesdeKml(
                    archivo.getInputStream(),
                    usuarioId,
                    nombreRuta,
                    descripcionRuta
                );

            resultado.put("tipo", "SEGUIMIENTO_GPS");
            resultado.put("archivo", nombreArchivo);

            return ResponseEntity.ok(resultado);

        } catch (Exception e) {

            return ResponseEntity.badRequest().body(
                Map.of(
                    "error",
                    e.getMessage() != null
                        ? e.getMessage()
                        : "Error procesando seguimiento GPS"
                )
            );
        }
    }
}
