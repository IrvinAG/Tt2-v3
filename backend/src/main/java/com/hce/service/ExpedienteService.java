package com.hce.service;

import com.hce.crypto.KeyManagementService;
import com.hce.dto.PacienteRequest;
import com.hce.entity.ExpedienteClinico;
import com.hce.entity.Paciente;
import com.hce.repository.ExpedienteClinicoRepository;
import com.hce.repository.PacienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class ExpedienteService {

    private final PacienteRepository pacienteRepo;
    private final ExpedienteClinicoRepository expedienteRepo;
    private final KeyManagementService keyManagement;

    public ExpedienteService(PacienteRepository pacienteRepo,
                              ExpedienteClinicoRepository expedienteRepo,
                              KeyManagementService keyManagement) {
        this.pacienteRepo = pacienteRepo;
        this.expedienteRepo = expedienteRepo;
        this.keyManagement = keyManagement;
    }

    /**
     * Crea un paciente con su expediente clínico y genera las claves criptográficas.
     */
    @Transactional
    public ExpedienteClinico crearPacienteConExpediente(PacienteRequest request) throws Exception {
        // Verificar CURP único
        if (pacienteRepo.existsByCurp(request.getCurp())) {
            throw new IllegalArgumentException("Ya existe un paciente con CURP: " + request.getCurp());
        }

        // Crear paciente
        Paciente paciente = new Paciente();
        paciente.setCurp(request.getCurp());
        paciente.setNombre(request.getNombre());
        paciente.setApellidoPaterno(request.getApellidoPaterno());
        paciente.setApellidoMaterno(request.getApellidoMaterno());
        paciente.setFechaNacimiento(request.getFechaNacimiento());
        paciente.setSexo(request.getSexo());
        paciente.setDomicilio(request.getDomicilio());
        paciente.setTelefono(request.getTelefono());
        paciente.setOcupacion(request.getOcupacion());
        paciente = pacienteRepo.save(paciente);

        // Crear expediente clínico (1:1 con paciente)
        ExpedienteClinico expediente = new ExpedienteClinico();
        expediente.setPaciente(paciente);
        expediente.setFechaCreacion(LocalDate.now());
        expediente.setEstablecimiento(request.getEstablecimiento());
        expediente = expedienteRepo.save(expediente);

        // Generar clave AES-256 dedicada para este expediente
        keyManagement.generateKeyForExpediente(expediente.getId());

        return expediente;
    }

    public ExpedienteClinico obtenerExpediente(Long id) {
        return expedienteRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Expediente no encontrado: " + id));
    }

    public ExpedienteClinico obtenerExpedientePorPaciente(Long pacienteId) {
        return expedienteRepo.findByPacienteId(pacienteId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró expediente para paciente: " + pacienteId));
    }
}
