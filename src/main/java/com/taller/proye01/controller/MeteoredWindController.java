package com.taller.proye01.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.taller.proye01.DTO.WindResponseDTO;
import com.taller.proye01.servicioIMP.WindProviderException;
import com.taller.proye01.servicioIMP.WindService;

@RestController
@RequestMapping("/api/meteored")
public class MeteoredWindController {

    private final WindService windService;

    public MeteoredWindController(WindService windService) {
        this.windService = windService;
    }

    @GetMapping("/wind")
    public WindResponseDTO getWind() {
        return windService.getWind();
    }

    @ExceptionHandler(WindProviderException.class)
    public ResponseEntity<ProblemDetail> handleProviderError(WindProviderException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, exception.getMessage());
        problem.setTitle("Servicio de viento no disponible");
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(problem);
    }
}
