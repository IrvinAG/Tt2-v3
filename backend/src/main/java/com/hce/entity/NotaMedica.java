package com.hce.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "nota_medica")
@Data
@NoArgsConstructor
public class NotaMedica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_expediente", nullable = false)
    private ExpedienteClinico expediente;

    @Column(nullable = false)
    private String tipoNota;

    @Column(nullable = false)
    private LocalDateTime fechaHoraRegistro;

    /** Contenido clínico cifrado con AES-256-GCM */
    @Column(columnDefinition = "BYTEA", nullable = false)
    private byte[] contenidoCifrado;

    /** Blind index HMAC-SHA256 del nombre del paciente */
    private String indiceNombre;

    /** Blind index HMAC-SHA256 del código CIE-10 */
    private String indiceCie10;

    /** Blind index HMAC-SHA256 del tipo de nota */
    private String indiceTipoNota;

    /** Hash SHA-256 del contenido original (texto plano) */
    @Column(nullable = false)
    private String hashContenido;

    /** ID de transacción en Hyperledger Fabric */
    private String txBlockchainId;
}
