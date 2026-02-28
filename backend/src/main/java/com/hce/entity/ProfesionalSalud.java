package com.hce.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "profesional_salud")
@Data
@NoArgsConstructor
public class ProfesionalSalud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String cedulaProfesional;

    @Column(nullable = false)
    private String nombreCompleto;

    @Column(nullable = false)
    private String tipoPersonal; // Medico, Auditor, Administrador

    // Credentials
    @Column(unique = true, nullable = false)
    private String username;

    @JsonIgnore
    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String rol; // ROLE_MEDICO, ROLE_AUDITOR, ROLE_ADMIN
}
