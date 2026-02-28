package com.hce.crypto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;

import static org.junit.jupiter.api.Assertions.*;

class SseIndexServiceTest {

    private SseIndexService service;

    @BeforeEach
    void setUp() {
        service = new SseIndexService();
    }

    @Test
    void testSameInputProducesSameIndex() throws Exception {
        SecretKey key = service.generateIndexKey();

        String index1 = service.generateIndex("nombre_paciente", "Carlos Olivares", key);
        String index2 = service.generateIndex("nombre_paciente", "Carlos Olivares", key);

        assertEquals(index1, index2, "Mismo campo+valor+key debe generar mismo indice");
    }

    @Test
    void testDifferentFieldsProduceDifferentIndexes() throws Exception {
        SecretKey key = service.generateIndexKey();

        String indexNombre = service.generateIndex("nombre_paciente", "Carlos", key);
        String indexCie = service.generateIndex("cie10", "Carlos", key);

        assertNotEquals(indexNombre, indexCie, "Diferentes campos deben generar indices distintos");
    }

    @Test
    void testDifferentValuesProduceDifferentIndexes() throws Exception {
        SecretKey key = service.generateIndexKey();

        String index1 = service.generateIndex("cie10", "M169", key);
        String index2 = service.generateIndex("cie10", "G500", key);

        assertNotEquals(index1, index2);
    }

    @Test
    void testDifferentKeysProduceDifferentIndexes() throws Exception {
        SecretKey key1 = service.generateIndexKey();
        SecretKey key2 = service.generateIndexKey();

        String index1 = service.generateIndex("nombre_paciente", "Carlos", key1);
        String index2 = service.generateIndex("nombre_paciente", "Carlos", key2);

        assertNotEquals(index1, index2, "Diferentes keys deben generar indices distintos");
    }

    @Test
    void testSearchTokenMatchesIndex() throws Exception {
        SecretKey key = service.generateIndexKey();

        String index = service.generateIndex("cie10", "M169", key);
        String token = service.generateSearchToken("cie10", "M169", key);

        assertEquals(index, token, "El token de busqueda debe coincidir con el indice");
    }

    @Test
    void testCaseInsensitive() throws Exception {
        SecretKey key = service.generateIndexKey();

        String index1 = service.generateIndex("nombre_paciente", "Carlos Olivares", key);
        String index2 = service.generateIndex("nombre_paciente", "carlos olivares", key);

        assertEquals(index1, index2, "La busqueda debe ser case-insensitive");
    }

    @Test
    void testIndexIsHexString() throws Exception {
        SecretKey key = service.generateIndexKey();
        String index = service.generateIndex("cie10", "M169", key);

        // HMAC-SHA256 produces 32 bytes = 64 hex chars
        assertEquals(64, index.length());
        assertTrue(index.matches("[0-9a-f]+"), "Index debe ser hex string");
    }
}
