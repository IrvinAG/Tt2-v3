package com.hce.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hce.crypto.AesGcmService;
import com.hce.crypto.HashService;
import com.hce.crypto.KeyManagementService;
import com.hce.crypto.SseIndexService;
import com.hce.dto.NotaMedicaRequest;
import com.hce.dto.NotaMedicaResponse;
import com.hce.entity.ExpedienteClinico;
import com.hce.entity.NotaMedica;
import com.hce.repository.ConsentimientoRepository;
import com.hce.repository.ExpedienteClinicoRepository;
import com.hce.repository.NotaMedicaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class NotaMedicaService {

    private final NotaMedicaRepository notaRepo;
    private final ExpedienteClinicoRepository expedienteRepo;
    private final ConsentimientoRepository consentimientoRepo;
    private final AesGcmService aesGcmService;
    private final SseIndexService sseIndexService;
    private final HashService hashService;
    private final KeyManagementService keyManagement;
    private final FabricService fabricService;
    private final ObjectMapper objectMapper;

    public NotaMedicaService(NotaMedicaRepository notaRepo,
                              ExpedienteClinicoRepository expedienteRepo,
                              ConsentimientoRepository consentimientoRepo,
                              AesGcmService aesGcmService,
                              SseIndexService sseIndexService,
                              HashService hashService,
                              KeyManagementService keyManagement,
                              FabricService fabricService,
                              ObjectMapper objectMapper) {
        this.notaRepo = notaRepo;
        this.expedienteRepo = expedienteRepo;
        this.consentimientoRepo = consentimientoRepo;
        this.aesGcmService = aesGcmService;
        this.sseIndexService = sseIndexService;
        this.hashService = hashService;
        this.keyManagement = keyManagement;
        this.fabricService = fabricService;
        this.objectMapper = objectMapper;
    }

    /**
     * Crea una nota médica con el flujo completo:
     * JSON -> validar consentimiento -> cifrar AES -> indices SSE -> BD -> hash SHA-256 -> Fabric
     */
    @Transactional
    public NotaMedicaResponse crearNota(NotaMedicaRequest request, Long profesionalId) throws Exception {
        // 1. Verificar que el expediente existe
        ExpedienteClinico expediente = expedienteRepo.findById(request.getExpedienteId())
                .orElseThrow(() -> new IllegalArgumentException("Expediente no encontrado"));

        // 2. Verificar consentimiento del paciente
        if (!consentimientoRepo.existsByPacienteId(expediente.getPaciente().getId())) {
            throw new IllegalStateException("No existe consentimiento del paciente. " +
                    "Debe registrar consentimiento antes de crear notas médicas.");
        }

        // 3. Serializar contenido clínico a bytes
        String jsonContent = objectMapper.writeValueAsString(request.getContenidoClinico());
        byte[] plaintext = jsonContent.getBytes(StandardCharsets.UTF_8);

        // 4. Obtener clave AES del expediente
        SecretKey aesKey = keyManagement.getKey(expediente.getId());

        // 5. Cifrar contenido con AES-256-GCM
        byte[] ciphertext = aesGcmService.encrypt(plaintext, aesKey);

        // 6. Generar blind indexes SSE
        SecretKey indexKey = keyManagement.getOrCreateIndexKey(expediente.getId());
        String indiceNombre = null;
        String indiceCie10 = null;
        String indiceTipoNota;

        if (request.getNombrePaciente() != null) {
            indiceNombre = sseIndexService.generateIndex("nombre_paciente",
                    request.getNombrePaciente(), indexKey);
        }
        if (request.getCie10Principal() != null) {
            indiceCie10 = sseIndexService.generateIndex("cie10",
                    request.getCie10Principal(), indexKey);
        }
        indiceTipoNota = sseIndexService.generateIndex("tipo_nota",
                request.getTipoNota(), indexKey);

        // 7. Calcular hash SHA-256 del contenido original
        String hashSHA256 = hashService.hash(plaintext);

        // 8. Persistir nota cifrada en PostgreSQL
        NotaMedica nota = new NotaMedica();
        nota.setExpediente(expediente);
        nota.setTipoNota(request.getTipoNota());
        nota.setFechaHoraRegistro(LocalDateTime.now());
        nota.setContenidoCifrado(ciphertext);
        nota.setIndiceNombre(indiceNombre);
        nota.setIndiceCie10(indiceCie10);
        nota.setIndiceTipoNota(indiceTipoNota);
        nota.setHashContenido(hashSHA256);
        nota = notaRepo.save(nota);

        // 9. Registrar en blockchain (o simulación)
        String txId = fabricService.registrarEvento(
                nota.getId(), profesionalId, hashSHA256,
                "FEA-" + profesionalId, "CREAR");
        nota.setTxBlockchainId(txId);
        notaRepo.save(nota);

        // 10. Construir respuesta
        NotaMedicaResponse response = new NotaMedicaResponse();
        response.setId(nota.getId());
        response.setExpedienteId(expediente.getId());
        response.setTipoNota(nota.getTipoNota());
        response.setFechaHoraRegistro(nota.getFechaHoraRegistro());
        response.setContenidoClinico(request.getContenidoClinico());
        response.setHashContenido(hashSHA256);
        response.setTxBlockchainId(txId);
        return response;
    }

    /**
     * Consulta una nota descifrada. Registra evento LEER en blockchain.
     */
    @Transactional
    public NotaMedicaResponse consultarNota(Long notaId, Long profesionalId) throws Exception {
        NotaMedica nota = notaRepo.findById(notaId)
                .orElseThrow(() -> new IllegalArgumentException("Nota no encontrada"));

        Long expedienteId = nota.getExpediente().getId();

        // Obtener clave y descifrar
        SecretKey aesKey = keyManagement.getKey(expedienteId);
        byte[] plaintext = aesGcmService.decrypt(nota.getContenidoCifrado(), aesKey);
        String jsonContent = new String(plaintext, StandardCharsets.UTF_8);

        @SuppressWarnings("unchecked")
        Map<String, Object> contenido = objectMapper.readValue(jsonContent, Map.class);

        // Registrar evento LEER en blockchain
        fabricService.registrarEvento(notaId, profesionalId, nota.getHashContenido(),
                "FEA-" + profesionalId, "LEER");

        NotaMedicaResponse response = new NotaMedicaResponse();
        response.setId(nota.getId());
        response.setExpedienteId(expedienteId);
        response.setTipoNota(nota.getTipoNota());
        response.setFechaHoraRegistro(nota.getFechaHoraRegistro());
        response.setContenidoClinico(contenido);
        response.setHashContenido(nota.getHashContenido());
        response.setTxBlockchainId(nota.getTxBlockchainId());
        return response;
    }

    /**
     * Búsqueda SSE: genera token HMAC y busca por blind index.
     */
    public List<NotaMedicaResponse> buscarPorSSE(String campo, String termino,
                                                  Long expedienteId) throws Exception {
        SecretKey indexKey = keyManagement.getOrCreateIndexKey(expedienteId);
        String token = sseIndexService.generateSearchToken(campo, termino, indexKey);

        List<NotaMedica> notas;
        switch (campo) {
            case "nombre_paciente" -> notas = notaRepo.findByIndiceNombre(token);
            case "cie10" -> notas = notaRepo.findByIndiceCie10(token);
            case "tipo_nota" -> notas = notaRepo.findByIndiceTipoNota(token);
            default -> throw new IllegalArgumentException("Campo de búsqueda no soportado: " + campo);
        }

        return notas.stream().map(nota -> {
            NotaMedicaResponse r = new NotaMedicaResponse();
            r.setId(nota.getId());
            r.setExpedienteId(nota.getExpediente().getId());
            r.setTipoNota(nota.getTipoNota());
            r.setFechaHoraRegistro(nota.getFechaHoraRegistro());
            r.setHashContenido(nota.getHashContenido());
            r.setTxBlockchainId(nota.getTxBlockchainId());
            // No descifrar en búsqueda — solo metadatos
            return r;
        }).collect(Collectors.toList());
    }

    /**
     * Obtiene todas las notas de un expediente (solo metadatos, sin descifrar).
     */
    public List<NotaMedicaResponse> listarNotasExpediente(Long expedienteId) {
        return notaRepo.findByExpedienteId(expedienteId).stream().map(nota -> {
            NotaMedicaResponse r = new NotaMedicaResponse();
            r.setId(nota.getId());
            r.setExpedienteId(expedienteId);
            r.setTipoNota(nota.getTipoNota());
            r.setFechaHoraRegistro(nota.getFechaHoraRegistro());
            r.setHashContenido(nota.getHashContenido());
            r.setTxBlockchainId(nota.getTxBlockchainId());
            return r;
        }).collect(Collectors.toList());
    }
}
