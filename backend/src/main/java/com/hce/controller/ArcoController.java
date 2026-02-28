package com.hce.controller;

import com.hce.service.ArcoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/arco")
@PreAuthorize("hasAuthority('ROLE_MEDICO')")
public class ArcoController {

    private final ArcoService arcoService;

    public ArcoController(ArcoService arcoService) {
        this.arcoService = arcoService;
    }

    /**
     * Ejecuta Crypto-Shredding: destruye la clave AES del expediente.
     * El contenido cifrado en la BD se vuelve irrecuperable.
     * El evento se registra inmutablemente en blockchain.
     */
    @PostMapping("/cancelar/{expedienteId}")
    public ResponseEntity<?> cancelarExpediente(@PathVariable Long expedienteId,
                                                 Authentication auth) {
        try {
            Long profesionalId = (Long) auth.getCredentials();
            String txId = arcoService.ejecutarCancelacion(expedienteId, profesionalId);
            return ResponseEntity.ok(Map.of(
                    "mensaje", "Crypto-Shredding ejecutado. Expediente " + expedienteId + " cancelado.",
                    "txBlockchainId", txId,
                    "detalle", "La clave AES ha sido destruida. El contenido cifrado es irrecuperable."
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
