package com.hce.crypto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class HashServiceTest {

    private HashService service;

    @BeforeEach
    void setUp() {
        service = new HashService();
    }

    @Test
    void testKnownVector() throws Exception {
        // SHA-256("abc") = ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad
        String hash = service.hash("abc".getBytes(StandardCharsets.UTF_8));
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", hash);
    }

    @Test
    void testEmptyInput() throws Exception {
        // SHA-256("") = e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855
        String hash = service.hash("".getBytes(StandardCharsets.UTF_8));
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", hash);
    }

    @Test
    void testDeterministic() throws Exception {
        byte[] data = "{\"diagnostico\":\"M169\"}".getBytes(StandardCharsets.UTF_8);
        String hash1 = service.hash(data);
        String hash2 = service.hash(data);
        assertEquals(hash1, hash2);
    }

    @Test
    void testDifferentInputsDifferentHashes() throws Exception {
        String hash1 = service.hash("nota1".getBytes(StandardCharsets.UTF_8));
        String hash2 = service.hash("nota2".getBytes(StandardCharsets.UTF_8));
        assertNotEquals(hash1, hash2);
    }

    @Test
    void testVerifySuccess() throws Exception {
        byte[] data = "contenido clinico".getBytes(StandardCharsets.UTF_8);
        String hash = service.hash(data);
        assertTrue(service.verify(data, hash));
    }

    @Test
    void testVerifyTamperingDetection() throws Exception {
        byte[] original = "contenido original".getBytes(StandardCharsets.UTF_8);
        String hash = service.hash(original);

        byte[] tampered = "contenido modificado".getBytes(StandardCharsets.UTF_8);
        assertFalse(service.verify(tampered, hash), "Debe detectar tampering");
    }

    @Test
    void testHashLength() throws Exception {
        String hash = service.hash("test".getBytes(StandardCharsets.UTF_8));
        assertEquals(64, hash.length(), "SHA-256 produce 64 caracteres hex");
    }
}
