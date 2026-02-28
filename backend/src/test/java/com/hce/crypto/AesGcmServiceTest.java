package com.hce.crypto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.AEADBadTagException;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class AesGcmServiceTest {

    private AesGcmService service;

    @BeforeEach
    void setUp() {
        service = new AesGcmService();
    }

    @Test
    void testEncryptDecryptRoundTrip() throws Exception {
        SecretKey key = service.generateKey();
        String original = "{\"diagnostico\":\"M169\",\"paciente\":\"Carlos Olivares\"}";
        byte[] plaintext = original.getBytes(StandardCharsets.UTF_8);

        byte[] encrypted = service.encrypt(plaintext, key);
        byte[] decrypted = service.decrypt(encrypted, key);

        assertEquals(original, new String(decrypted, StandardCharsets.UTF_8));
    }

    @Test
    void testEncryptedDiffersFromPlaintext() throws Exception {
        SecretKey key = service.generateKey();
        byte[] plaintext = "Datos sensibles del paciente".getBytes(StandardCharsets.UTF_8);

        byte[] encrypted = service.encrypt(plaintext, key);

        assertNotEquals(new String(plaintext), new String(encrypted));
        assertTrue(encrypted.length > plaintext.length); // IV + tag overhead
    }

    @Test
    void testDifferentIVPerEncryption() throws Exception {
        SecretKey key = service.generateKey();
        byte[] plaintext = "Mismo contenido".getBytes(StandardCharsets.UTF_8);

        byte[] enc1 = service.encrypt(plaintext, key);
        byte[] enc2 = service.encrypt(plaintext, key);

        // Misma clave, mismo plaintext, pero IVs diferentes -> ciphertexts diferentes
        assertFalse(java.util.Arrays.equals(enc1, enc2));
    }

    @Test
    void testWrongKeyFails() throws Exception {
        SecretKey key1 = service.generateKey();
        SecretKey key2 = service.generateKey();
        byte[] plaintext = "Contenido clínico".getBytes(StandardCharsets.UTF_8);

        byte[] encrypted = service.encrypt(plaintext, key1);

        assertThrows(Exception.class, () -> service.decrypt(encrypted, key2));
    }

    @Test
    void testTamperedCiphertextFails() throws Exception {
        SecretKey key = service.generateKey();
        byte[] plaintext = "Nota de evolución".getBytes(StandardCharsets.UTF_8);

        byte[] encrypted = service.encrypt(plaintext, key);
        // Tamper: flip a bit in the ciphertext portion
        encrypted[encrypted.length - 1] ^= 0xFF;

        assertThrows(AEADBadTagException.class, () -> service.decrypt(encrypted, key));
    }
}
