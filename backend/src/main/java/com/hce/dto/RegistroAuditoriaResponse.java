package com.hce.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RegistroAuditoriaResponse {
    private String txBlockchainId;
    private LocalDateTime timestamp;
    private String profesionalNombre;
    private Long profesionalId;
    private String tipoOperacion; // CREAR, LEER, MODIFICAR, ARCO_CANCELACION
    private Long idNota;
    private String hashNota;
}
