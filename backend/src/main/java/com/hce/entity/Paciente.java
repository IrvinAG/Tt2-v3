package com.hce.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "paciente")
@Data
@NoArgsConstructor
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 18)
    private String curp;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellidoPaterno;

    private String apellidoMaterno;

    @Column(nullable = false)
    private String fechaNacimiento;

    @Column(nullable = false, length = 20)
    private String sexo;

    private String domicilio;

    private String telefono;

    private String ocupacion;
}
