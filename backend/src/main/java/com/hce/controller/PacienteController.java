package com.hce.controller;

import com.hce.dto.PacienteRequest;
import com.hce.entity.ExpedienteClinico;
import com.hce.entity.Paciente;
import com.hce.repository.PacienteRepository;
import com.hce.service.ExpedienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pacientes")
@PreAuthorize("hasAuthority('ROLE_MEDICO')")
public class PacienteController {

    private final PacienteRepository pacienteRepo;
    private final ExpedienteService expedienteService;

    public PacienteController(PacienteRepository pacienteRepo,
                               ExpedienteService expedienteService) {
        this.pacienteRepo = pacienteRepo;
        this.expedienteService = expedienteService;
    }

    @PostMapping
    public ResponseEntity<?> crearPaciente(@Valid @RequestBody PacienteRequest request) {
        try {
            ExpedienteClinico expediente = expedienteService.crearPacienteConExpediente(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "pacienteId", expediente.getPaciente().getId(),
                    "expedienteId", expediente.getId(),
                    "mensaje", "Paciente y expediente creados exitosamente"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Paciente>> listarPacientes() {
        return ResponseEntity.ok(pacienteRepo.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Paciente> obtenerPaciente(@PathVariable Long id) {
        return pacienteRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
