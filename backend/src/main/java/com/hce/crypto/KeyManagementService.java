package com.hce.crypto;

import com.hce.entity.KeyStore;
import com.hce.repository.KeyStoreRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Arrays;
import java.util.Optional;

/**
 * Gestión de claves AES por expediente.
 * Soporta Crypto-Shredding: destrucción irreversible de la clave
 * para cumplir derechos ARCO (cancelación).
 */
@Service
public class KeyManagementService {

    private static final Logger log = LoggerFactory.getLogger(KeyManagementService.class);

    private final AesGcmService aesGcmService;
    private final SseIndexService sseIndexService;
    private final KeyStoreRepository keyStoreRepository;

    public KeyManagementService(AesGcmService aesGcmService,
                                 SseIndexService sseIndexService,
                                 KeyStoreRepository keyStoreRepository) {
        this.aesGcmService = aesGcmService;
        this.sseIndexService = sseIndexService;
        this.keyStoreRepository = keyStoreRepository;
    }

    /**
     * Genera y almacena una nueva clave AES-256 para un expediente.
     */
    public SecretKey generateKeyForExpediente(Long expedienteId) throws Exception {
        SecretKey key = aesGcmService.generateKey();

        KeyStore ks = new KeyStore();
        ks.setExpedienteId(expedienteId);
        ks.setClaveEncoded(key.getEncoded());
        ks.setActiva(true);
        keyStoreRepository.save(ks);

        log.info("CRYPTO: clave AES-256 generada para expediente {}", expedienteId);
        return key;
    }

    /**
     * Recupera la clave AES de un expediente.
     *
     * @throws IllegalStateException si la clave fue destruida (Crypto-Shredding)
     */
    public SecretKey getKey(Long expedienteId) {
        KeyStore ks = keyStoreRepository.findByExpedienteIdAndActivaTrue(expedienteId)
                .orElseThrow(() -> new IllegalStateException(
                        "Clave no disponible para expediente " + expedienteId +
                        ". Puede haber sido destruida por Crypto-Shredding (ARCO)."));
        return aesGcmService.keyFromBytes(ks.getClaveEncoded());
    }

    /**
     * Genera y almacena una clave de índice SSE para un expediente.
     */
    public SecretKey getOrCreateIndexKey(Long expedienteId) throws Exception {
        Optional<KeyStore> existing = keyStoreRepository.findByExpedienteIdAndActivaTrue(expedienteId);
        if (existing.isPresent() && existing.get().getIndexKeyEncoded() != null) {
            return sseIndexService.indexKeyFromBytes(existing.get().getIndexKeyEncoded());
        }

        SecretKey indexKey = sseIndexService.generateIndexKey();

        if (existing.isPresent()) {
            KeyStore ks = existing.get();
            ks.setIndexKeyEncoded(indexKey.getEncoded());
            keyStoreRepository.save(ks);
            log.info("CRYPTO: clave de índice SSE generada para expediente {}", expedienteId);
        }

        return indexKey;
    }

    /**
     * CRYPTO-SHREDDING: Destruye irreversiblemente la clave del expediente.
     * Post-shredding, el contenido cifrado en la BD es irrecuperable.
     */
    public void shredKey(Long expedienteId) {
        KeyStore ks = keyStoreRepository.findByExpedienteIdAndActivaTrue(expedienteId)
                .orElseThrow(() -> new IllegalStateException(
                        "No existe clave activa para expediente " + expedienteId));

        // Overwrite key material in memory before deleting from DB
        Arrays.fill(ks.getClaveEncoded(), (byte) 0);
        if (ks.getIndexKeyEncoded() != null) {
            Arrays.fill(ks.getIndexKeyEncoded(), (byte) 0);
        }

        keyStoreRepository.delete(ks);
        log.warn("CRYPTO-SHREDDING: clave destruida para expediente {}", expedienteId);
    }

    /**
     * Verifica si un expediente tiene clave activa.
     */
    public boolean isKeyActive(Long expedienteId) {
        return keyStoreRepository.findByExpedienteIdAndActivaTrue(expedienteId).isPresent();
    }
}
