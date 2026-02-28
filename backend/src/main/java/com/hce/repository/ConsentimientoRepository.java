package com.hce.repository;

import com.hce.entity.Consentimiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConsentimientoRepository extends JpaRepository<Consentimiento, Long> {
    List<Consentimiento> findByPacienteId(Long pacienteId);
    boolean existsByPacienteId(Long pacienteId);
}
