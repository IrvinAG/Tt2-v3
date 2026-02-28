package com.hce.controller;

import com.hce.dto.NotaMedicaRequest;
import com.hce.dto.NotaMedicaResponse;
import com.hce.service.NotaMedicaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notas")
@PreAuthorize("hasAuthority('ROLE_MEDICO')")
public class NotaMedicaController {

    private final NotaMedicaService notaService;

    public NotaMedicaController(NotaMedicaService notaService) {
        this.notaService = notaService;
    }

    @PostMapping
    public ResponseEntity<?> crearNota(@Valid @RequestBody NotaMedicaRequest request,
                                        Authentication auth) {
        try {
            Long profesionalId = (Long) auth.getCredentials();
            NotaMedicaResponse response = notaService.crearNota(request, profesionalId);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> consultarNota(@PathVariable Long id, Authentication auth) {
        try {
            Long profesionalId = (Long) auth.getCredentials();
            NotaMedicaResponse response = notaService.consultarNota(id, profesionalId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/expediente/{expedienteId}")
    public ResponseEntity<List<NotaMedicaResponse>> listarNotas(@PathVariable Long expedienteId) {
        return ResponseEntity.ok(notaService.listarNotasExpediente(expedienteId));
    }
}
