package com.taller.proye01.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.taller.proye01.DTO.AvisoRequestDTO;
import com.taller.proye01.DTO.AvisoResponseDTO;
import com.taller.proye01.servicio.AvisoService;

@RestController
@RequestMapping("/api/avisos")
@CrossOrigin(origins = "*")
public class AvisoController {

    private final AvisoService avisoService;

    public AvisoController(
            AvisoService avisoService) {

        this.avisoService = avisoService;
    }

    @GetMapping
    public ResponseEntity<List<AvisoResponseDTO>> listar() {

        return ResponseEntity.ok(
                avisoService.listar()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<AvisoResponseDTO> obtener(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                avisoService.obtenerPorId(id)
        );
    }

    @PostMapping
    public ResponseEntity<AvisoResponseDTO> guardar(
            @RequestBody AvisoRequestDTO dto) {

        return ResponseEntity.ok(
                avisoService.guardar(dto)
        );
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<AvisoResponseDTO> cambiarEstado(
            @PathVariable Integer id,
            @RequestBody Map<String, Object> payload) {

        Object estado = payload.get("estado");

        if (estado == null) {
            throw new RuntimeException(
                    "El campo estado es obligatorio"
            );
        }

        return ResponseEntity.ok(
                avisoService.cambiarEstado(
                        id,
                        estado.toString()
                )
        );
    }

    @PutMapping("/{id}/confianza")
    public ResponseEntity<AvisoResponseDTO> cambiarConfianza(
            @PathVariable Integer id,
            @RequestBody Map<String, Object> payload) {

        Object confianza =
                payload.get("nivelConfianza");

        if (confianza == null) {
            throw new RuntimeException(
                    "El campo nivelConfianza es obligatorio"
            );
        }

        return ResponseEntity.ok(
                avisoService.cambiarConfianza(
                        id,
                        confianza.toString()
                )
        );
    }

    
    @DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
    	avisoService.eliminar(id);
	    return ResponseEntity.noContent().build();
	}
    
    @GetMapping("/buscar/estado")
    public ResponseEntity<List<AvisoResponseDTO>> buscarPorEstado(
            @RequestParam String estado) {

        return ResponseEntity.ok(
                avisoService.buscarPorEstado(estado)
        );
    }
}