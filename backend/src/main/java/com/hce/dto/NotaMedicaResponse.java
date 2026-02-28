package com.hce.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class NotaMedicaResponse {
    private Long id;
    private Long expedienteId;
    private String tipoNota;
    private LocalDateTime fechaHoraRegistro;
    private Map<String, Object> contenidoClinico; // descifrado
    private String hashContenido;
    private String txBlockchainId;
}
