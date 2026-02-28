package com.hce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UsuarioRequest {
    @NotBlank
    @Size(min = 3, max = 50)
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Username solo puede contener letras, números, puntos, guiones y guiones bajos")
    private String username;

    @NotBlank
    @Size(min = 8, max = 128, message = "La contraseña debe tener entre 8 y 128 caracteres")
    private String password;

    @NotBlank
    private String cedulaProfesional;

    @NotBlank
    @Size(max = 200)
    private String nombreCompleto;

    @NotBlank
    private String tipoPersonal;

    @NotBlank
    @Pattern(regexp = "^(ROLE_MEDICO|ROLE_AUDITOR|ROLE_ADMIN)$", message = "Rol debe ser ROLE_MEDICO, ROLE_AUDITOR o ROLE_ADMIN")
    private String rol;
}
