package com.hce.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Espejo off-chain del registro on-chain para consultas rápidas.
 * La fuente de verdad es el ledger de Hyperledger Fabric.
 */
@Entity
@Table(name = "registro_cripto")
@Data
@NoArgsConstructor
public class RegistroCripto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long idNota;

    @Column(nullable = false)
    private Long idProfesional;

    @Column(nullable = false)
    private String hashNota;

    private String feaFirma;

    @Column(unique = true)
    private String txBlockchainId;

    /** CREAR, LEER, MODIFICAR, ARCO_CANCELACION */
    @Column(nullable = false)
    private String tipoOperacion;

    @Column(nullable = false)
    private LocalDateTime timestamp;
}
