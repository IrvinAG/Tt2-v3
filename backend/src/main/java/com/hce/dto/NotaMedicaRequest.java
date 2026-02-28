package com.hce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Map;

@Data
public class NotaMedicaRequest {
    @NotNull
    private Long expedienteId;

    @NotBlank
    @Size(max = 100)
    private String tipoNota;

    /**
     * Contenido clínico como JSON libre (somatometría, antecedentes,
     * diagnósticos occidental/MTCH, plan terapéutico con puntos de acupuntura).
     */
    @NotNull
    private Map<String, Object> contenidoClinico;

    @Size(max = 200)
    private String nombrePaciente;

    @Size(max = 20)
    private String cie10Principal;
}
