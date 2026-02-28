package com.hce.controller;

import com.hce.dto.ConsentimientoRequest;
import com.hce.entity.Consentimiento;
import com.hce.entity.Paciente;
import com.hce.repository.ConsentimientoRepository;
import com.hce.repository.PacienteRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/consentimiento")
@PreAuthorize("hasAuthority('ROLE_MEDICO')")
public class ConsentimientoController {

    private final ConsentimientoRepository consentimientoRepo;
    private final PacienteRepository pacienteRepo;

    public ConsentimientoController(ConsentimientoRepository consentimientoRepo,
                                     PacienteRepository pacienteRepo) {
        this.consentimientoRepo = consentimientoRepo;
        this.pacienteRepo = pacienteRepo;
    }

    @PostMapping
    public ResponseEntity<?> registrarConsentimiento(@Valid @RequestBody ConsentimientoRequest request) {
        Paciente paciente = pacienteRepo.findById(request.getPacienteId())
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));

        Consentimiento c = new Consentimiento();
        c.setPaciente(paciente);
        c.setTipoConsentimiento(request.getTipoConsentimiento());
        c.setFechaHora(LocalDateTime.now());
        c = consentimientoRepo.save(c);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", c.getId(),
                "mensaje", "Consentimiento registrado exitosamente"
        ));
    }

    @GetMapping("/paciente/{pacienteId}")
    public ResponseEntity<List<Consentimiento>> listar(@PathVariable Long pacienteId) {
        return ResponseEntity.ok(consentimientoRepo.findByPacienteId(pacienteId));
    }
}
