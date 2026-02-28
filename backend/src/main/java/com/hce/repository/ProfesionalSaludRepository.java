package com.hce.repository;

import com.hce.entity.ProfesionalSalud;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProfesionalSaludRepository extends JpaRepository<ProfesionalSalud, Long> {
    Optional<ProfesionalSalud> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByCedulaProfesional(String cedula);
}
