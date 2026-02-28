package com.hce.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BusquedaRequest {
    @NotBlank
    private String campo; // nombre_paciente, cie10, tipo_nota
    @NotBlank
    private String termino;
}
