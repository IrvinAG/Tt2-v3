package com.hce.crypto;

import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Arrays;

@Service
public class AesGcmService {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int GCM_TAG_LENGTH = 128; // bits
    private static final int IV_LENGTH = 12; // bytes (96 bits)
    private static final int KEY_LENGTH = 256; // bits
    private static final int MAX_PLAINTEXT_SIZE = 10 * 1024 * 1024; // 10 MB

    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Genera una nueva clave AES-256.
     */
    public SecretKey generateKey() throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(KEY_LENGTH, secureRandom);
        return keyGen.generateKey();
    }

    /**
     * Reconstruye una SecretKey a partir de bytes raw.
     */
    public SecretKey keyFromBytes(byte[] keyBytes) {
        if (keyBytes == null || keyBytes.length != KEY_LENGTH / 8) {
            throw new IllegalArgumentException("Clave AES debe tener exactamente 32 bytes");
        }
        return new SecretKeySpec(keyBytes, "AES");
    }

    /**
     * Cifra con AES-256-GCM. Retorna IV (12 bytes) + ciphertext+tag concatenados.
     */
    public byte[] encrypt(byte[] plaintext, SecretKey key) throws Exception {
        if (plaintext == null || plaintext.length == 0) {
            throw new IllegalArgumentException("El texto plano no puede estar vacío");
        }
        if (plaintext.length > MAX_PLAINTEXT_SIZE) {
            throw new IllegalArgumentException("El contenido excede el tamaño máximo permitido");
        }

        byte[] iv = new byte[IV_LENGTH];
        secureRandom.nextBytes(iv);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);

        byte[] ciphertext = cipher.doFinal(plaintext);

        // Concatenar: IV || ciphertext (incluye tag GCM)
        byte[] result = new byte[IV_LENGTH + ciphertext.length];
        System.arraycopy(iv, 0, result, 0, IV_LENGTH);
        System.arraycopy(ciphertext, 0, result, IV_LENGTH, ciphertext.length);
        return result;
    }

    /**
     * Descifra AES-256-GCM. Espera formato: IV (12 bytes) || ciphertext+tag.
     */
    public byte[] decrypt(byte[] encryptedData, SecretKey key) throws Exception {
        if (encryptedData == null || encryptedData.length <= IV_LENGTH) {
            throw new IllegalArgumentException("Datos cifrados inválidos o demasiado cortos");
        }

        byte[] iv = Arrays.copyOfRange(encryptedData, 0, IV_LENGTH);
        byte[] ciphertext = Arrays.copyOfRange(encryptedData, IV_LENGTH, encryptedData.length);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);

        return cipher.doFinal(ciphertext);
    }
}
