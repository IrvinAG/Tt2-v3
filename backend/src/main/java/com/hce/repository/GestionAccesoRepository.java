package com.hce.repository;

import com.hce.entity.GestionAcceso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GestionAccesoRepository extends JpaRepository<GestionAcceso, Long> {
    List<GestionAcceso> findByPacienteId(Long pacienteId);
    List<GestionAcceso> findByProfesionalId(Long profesionalId);
    Optional<GestionAcceso> findByPacienteIdAndProfesionalId(Long pacienteId, Long profesionalId);
}
