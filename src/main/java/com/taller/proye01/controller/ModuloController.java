package com.taller.proye01.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.taller.proye01.servicio.ModuloService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/modulos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ModuloController {

    private final ModuloService moduloService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> listar(
            @RequestParam(
                name = "soloActivos",
                defaultValue = "false"
            ) boolean soloActivos) {

        return ResponseEntity.ok(moduloService.listar());
    }
}