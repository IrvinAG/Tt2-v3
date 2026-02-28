package com.hce.controller;

import com.hce.dto.NotaMedicaResponse;
import com.hce.service.NotaMedicaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/buscar")
@PreAuthorize("hasAuthority('ROLE_MEDICO')")
public class BusquedaController {

    private final NotaMedicaService notaService;

    public BusquedaController(NotaMedicaService notaService) {
        this.notaService = notaService;
    }

    /**
     * Búsqueda SSE: el término nunca llega en texto plano a la BD.
     * El backend genera el HMAC token y busca por blind index.
     */
    @GetMapping
    public ResponseEntity<?> buscar(
            @RequestParam String campo,
            @RequestParam String termino,
            @RequestParam Long expedienteId) {
        try {
            List<NotaMedicaResponse> resultados = notaService.buscarPorSSE(
                    campo, termino, expedienteId);
            return ResponseEntity.ok(resultados);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
