package com.hce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PacienteRequest {
    @NotBlank
    @Size(min = 18, max = 18, message = "CURP debe tener exactamente 18 caracteres")
    @Pattern(regexp = "^[A-Z]{4}\\d{6}[HM][A-Z]{5}[A-Z0-9]\\d$", message = "Formato de CURP inválido")
    private String curp;

    @NotBlank
    @Size(max = 100)
    private String nombre;

    @NotBlank
    @Size(max = 100)
    private String apellidoPaterno;

    @Size(max = 100)
    private String apellidoMaterno;

    @NotBlank
    private String fechaNacimiento;

    @NotBlank
    @Pattern(regexp = "^(Masculino|Femenino|Otro)$", message = "Sexo debe ser Masculino, Femenino u Otro")
    private String sexo;

    @Size(max = 300)
    private String domicilio;

    @Size(max = 20)
    private String telefono;

    @Size(max = 100)
    private String ocupacion;

    @NotBlank
    @Size(max = 200)
    private String establecimiento;
}
