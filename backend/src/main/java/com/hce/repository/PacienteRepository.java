package com.hce.repository;

import com.hce.entity.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    Optional<Paciente> findByCurp(String curp);
    boolean existsByCurp(String curp);
}
