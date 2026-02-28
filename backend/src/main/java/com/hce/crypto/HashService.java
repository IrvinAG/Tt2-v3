package com.hce.crypto;

import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.util.HexFormat;

/**
 * Servicio de hashing SHA-256 para integridad de notas médicas.
 * El hash se almacena on-chain en Hyperledger Fabric.
 */
@Service
public class HashService {

    private static final String ALGORITHM = "SHA-256";

    /**
     * Calcula el hash SHA-256 de los datos proporcionados.
     *
     * @param data bytes del contenido clínico (texto plano, antes de cifrar)
     * @return hex string del hash SHA-256
     */
    public String hash(byte[] data) throws Exception {
        MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
        byte[] hashBytes = digest.digest(data);
        return HexFormat.of().formatHex(hashBytes);
    }

    /**
     * Verifica que un hash coincida con el contenido.
     * Usa comparación de tiempo constante para prevenir ataques de timing.
     *
     * @param data         contenido original
     * @param expectedHash hash esperado (hex)
     * @return true si coinciden, false si hay tampering
     */
    public boolean verify(byte[] data, String expectedHash) throws Exception {
        byte[] actualHashBytes = MessageDigest.getInstance(ALGORITHM).digest(data);
        byte[] expectedHashBytes = HexFormat.of().parseHex(expectedHash.toLowerCase());
        return MessageDigest.isEqual(actualHashBytes, expectedHashBytes);
    }
}
