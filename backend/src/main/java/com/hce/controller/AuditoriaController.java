package com.hce.controller;

import com.hce.dto.RegistroAuditoriaResponse;
import com.hce.dto.VerificacionIntegridadResponse;
import com.hce.service.AuditoriaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auditoria")
@PreAuthorize("hasAuthority('ROLE_AUDITOR')")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    /**
     * Consulta bitácora de un expediente.
     * Retorna: TX ID, timestamp, quién (profesional), qué hizo (CREAR/LEER/MODIFICAR/ARCO_CANCELACION).
     * NUNCA retorna contenido clínico.
     */
    @GetMapping("/bitacora/{expedienteId}")
    public ResponseEntity<List<RegistroAuditoriaResponse>> consultarBitacora(
            @PathVariable Long expedienteId) {
        return ResponseEntity.ok(auditoriaService.consultarBitacora(expedienteId));
    }

    /**
     * Verifica integridad de una nota:
     * recalcula hash SHA-256 off-chain y compara con el valor on-chain.
     */
    @GetMapping("/verificar/{notaId}")
    public ResponseEntity<?> verificarIntegridad(@PathVariable Long notaId) {
        try {
            VerificacionIntegridadResponse response = auditoriaService.verificarIntegridad(notaId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
