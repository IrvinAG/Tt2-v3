package com.hce.repository;

import com.hce.entity.ExpedienteClinico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExpedienteClinicoRepository extends JpaRepository<ExpedienteClinico, Long> {
    Optional<ExpedienteClinico> findByPacienteId(Long pacienteId);
}
