package com.hce.service;

import com.hce.crypto.KeyManagementService;
import com.hce.entity.NotaMedica;
import com.hce.repository.NotaMedicaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio para derechos ARCO (Acceso, Rectificación, Cancelación, Oposición).
 * Implementa Crypto-Shredding para cancelación efectiva.
 */
@Service
public class ArcoService {

    private final KeyManagementService keyManagement;
    private final FabricService fabricService;
    private final NotaMedicaRepository notaRepo;

    public ArcoService(KeyManagementService keyManagement,
                        FabricService fabricService,
                        NotaMedicaRepository notaRepo) {
        this.keyManagement = keyManagement;
        this.fabricService = fabricService;
        this.notaRepo = notaRepo;
    }

    /**
     * Ejecuta Crypto-Shredding: destruye la clave AES del expediente,
     * haciendo todo el contenido cifrado irrecuperable.
     * Registra el evento inmutablemente en blockchain.
     */
    @Transactional
    public String ejecutarCancelacion(Long expedienteId, Long profesionalId) {
        // Verificar que la clave existe y está activa
        if (!keyManagement.isKeyActive(expedienteId)) {
            throw new IllegalStateException(
                    "El expediente ya fue cancelado previamente (clave destruida).");
        }

        // Destruir clave AES (Crypto-Shredding)
        keyManagement.shredKey(expedienteId);

        // Registrar evento en blockchain para cada nota del expediente
        List<NotaMedica> notas = notaRepo.findByExpedienteId(expedienteId);
        String txId = null;
        for (NotaMedica nota : notas) {
            txId = fabricService.registrarEvento(
                    nota.getId(), profesionalId,
                    "SHREDDED-" + expedienteId,
                    "FEA-" + profesionalId,
                    "ARCO_CANCELACION");
        }

        // Si no hay notas, registrar evento genérico
        if (notas.isEmpty()) {
            txId = fabricService.registrarEvento(
                    0L, profesionalId,
                    "SHREDDED-" + expedienteId,
                    "FEA-" + profesionalId,
                    "ARCO_CANCELACION");
        }

        return txId;
    }
}
