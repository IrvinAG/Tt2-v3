package com.hce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VerificacionIntegridadResponse {
    private Long idNota;
    private String hashOnChain;
    private String hashRecalculado;
    private boolean integridadValidada;
    private String mensaje;
}
