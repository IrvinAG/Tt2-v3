package com.hce.crypto;

import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Searchable Symmetric Encryption via HMAC-SHA256 blind indexes.
 *
 * Para cada campo buscable se genera un HMAC determinístico.
 * El servidor de BD solo almacena y compara HMACs, nunca ve texto plano.
 */
@Service
public class SseIndexService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final int INDEX_KEY_LENGTH = 32; // bytes

    /**
     * Genera una clave dedicada para indices SSE.
     */
    public SecretKey generateIndexKey() {
        byte[] keyBytes = new byte[INDEX_KEY_LENGTH];
        new SecureRandom().nextBytes(keyBytes);
        return new SecretKeySpec(keyBytes, HMAC_ALGORITHM);
    }

    /**
     * Reconstruye la clave de indice a partir de bytes.
     */
    public SecretKey indexKeyFromBytes(byte[] keyBytes) {
        return new SecretKeySpec(keyBytes, HMAC_ALGORITHM);
    }

    /**
     * Genera un blind index para un campo y valor dados.
     *
     * @param fieldName nombre del campo (ej. "nombre_paciente", "cie10")
     * @param value     valor en texto plano a indexar
     * @param indexKey  clave secreta para HMAC
     * @return hex string del HMAC-SHA256
     */
    public String generateIndex(String fieldName, String value, SecretKey indexKey) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        mac.init(indexKey);

        // Concatenar field + ":" + valor normalizado (lowercase, trim)
        String normalized = fieldName + ":" + value.toLowerCase().trim();
        byte[] hmacBytes = mac.doFinal(normalized.getBytes(StandardCharsets.UTF_8));

        return HexFormat.of().formatHex(hmacBytes);
    }

    /**
     * Genera el token de búsqueda (idéntico a generateIndex).
     * El servidor de BD recibe este token y hace WHERE indice = :token.
     */
    public String generateSearchToken(String fieldName, String searchTerm, SecretKey indexKey) throws Exception {
        return generateIndex(fieldName, searchTerm, indexKey);
    }
}
