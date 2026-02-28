package com.hce.service;

import com.hce.crypto.HashService;
import com.hce.crypto.KeyManagementService;
import com.hce.dto.RegistroAuditoriaResponse;
import com.hce.dto.VerificacionIntegridadResponse;
import com.hce.entity.NotaMedica;
import com.hce.entity.ProfesionalSalud;
import com.hce.entity.RegistroCripto;
import com.hce.repository.NotaMedicaRepository;
import com.hce.repository.ProfesionalSaludRepository;
import com.hce.repository.RegistroCriptoRepository;
import com.hce.crypto.AesGcmService;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuditoriaService {

    private final RegistroCriptoRepository registroRepo;
    private final NotaMedicaRepository notaRepo;
    private final ProfesionalSaludRepository profesionalRepo;
    private final HashService hashService;
    private final KeyManagementService keyManagement;
    private final AesGcmService aesGcmService;
    private final FabricService fabricService;

    public AuditoriaService(RegistroCriptoRepository registroRepo,
                             NotaMedicaRepository notaRepo,
                             ProfesionalSaludRepository profesionalRepo,
                             HashService hashService,
                             KeyManagementService keyManagement,
                             AesGcmService aesGcmService,
                             FabricService fabricService) {
        this.registroRepo = registroRepo;
        this.notaRepo = notaRepo;
        this.profesionalRepo = profesionalRepo;
        this.hashService = hashService;
        this.keyManagement = keyManagement;
        this.aesGcmService = aesGcmService;
        this.fabricService = fabricService;
    }

    /**
     * Consulta la bitácora de operaciones sobre las notas de un expediente.
     * El auditor ve: TX ID, timestamp, quién, qué tipo de operación (CREAR/LEER/MODIFICAR/ARCO_CANCELACION).
     * NUNCA ve el contenido clínico.
     */
    public List<RegistroAuditoriaResponse> consultarBitacora(Long expedienteId) {
        List<NotaMedica> notas = notaRepo.findByExpedienteId(expedienteId);

        return notas.stream()
                .flatMap(nota -> registroRepo.findByIdNotaOrderByTimestampDesc(nota.getId()).stream())
                .map(registro -> {
                    RegistroAuditoriaResponse r = new RegistroAuditoriaResponse();
                    r.setTxBlockchainId(registro.getTxBlockchainId());
                    r.setTimestamp(registro.getTimestamp());
                    r.setProfesionalId(registro.getIdProfesional());
                    r.setTipoOperacion(registro.getTipoOperacion());
                    r.setIdNota(registro.getIdNota());
                    r.setHashNota(registro.getHashNota());

                    // Obtener nombre del profesional
                    profesionalRepo.findById(registro.getIdProfesional())
                            .ifPresent(p -> r.setProfesionalNombre(p.getNombreCompleto()));

                    return r;
                })
                .collect(Collectors.toList());
    }

    /**
     * Verifica integridad: recalcula hash SHA-256 del contenido off-chain
     * y lo compara con el valor almacenado on-chain.
     */
    public VerificacionIntegridadResponse verificarIntegridad(Long notaId) throws Exception {
        NotaMedica nota = notaRepo.findById(notaId)
                .orElseThrow(() -> new IllegalArgumentException("Nota no encontrada: " + notaId));

        String hashOnChain = fabricService.obtenerHashOnChain(notaId);

        if (hashOnChain == null) {
            return new VerificacionIntegridadResponse(
                    notaId, null, null, false,
                    "No se encontró registro on-chain para esta nota.");
        }

        // Intentar descifrar para recalcular hash
        try {
            Long expedienteId = nota.getExpediente().getId();
            SecretKey aesKey = keyManagement.getKey(expedienteId);
            byte[] plaintext = aesGcmService.decrypt(nota.getContenidoCifrado(), aesKey);
            String hashRecalculado = hashService.hash(plaintext);

            boolean integra = hashRecalculado.equalsIgnoreCase(hashOnChain);
            String mensaje = integra
                    ? "Integridad Validada: el hash coincide."
                    : "ALERTA DE TAMPERING: el hash NO coincide. Posible alteración del documento.";

            return new VerificacionIntegridadResponse(
                    notaId, hashOnChain, hashRecalculado, integra, mensaje);

        } catch (IllegalStateException e) {
            // Clave destruida por Crypto-Shredding
            return new VerificacionIntegridadResponse(
                    notaId, hashOnChain, "N/A (clave destruida)", false,
                    "Expediente cancelado por ARCO. Clave destruida (Crypto-Shredding). " +
                    "No es posible recalcular el hash.");
        }
    }
}
