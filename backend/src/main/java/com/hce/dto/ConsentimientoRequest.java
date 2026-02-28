package com.hce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ConsentimientoRequest {
    @NotNull
    private Long pacienteId;
    @NotBlank
    private String tipoConsentimiento;
}
