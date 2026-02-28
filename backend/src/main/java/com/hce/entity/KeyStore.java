package com.hce.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "key_store")
@Data
@NoArgsConstructor
public class KeyStore {

    @Id
    @Column(name = "expediente_id")
    private Long expedienteId;

    /** Clave AES-256 encoded (raw bytes) */
    @Column(columnDefinition = "BYTEA", nullable = false)
    private byte[] claveEncoded;

    /** Clave HMAC para indices SSE (raw bytes) */
    @Column(columnDefinition = "BYTEA")
    private byte[] indexKeyEncoded;

    /** false = clave destruida por Crypto-Shredding */
    @Column(nullable = false)
    private boolean activa = true;
}
