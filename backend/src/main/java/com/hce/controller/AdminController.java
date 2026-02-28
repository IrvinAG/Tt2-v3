package com.hce.controller;

import com.hce.dto.UsuarioRequest;
import com.hce.entity.ProfesionalSalud;
import com.hce.repository.ProfesionalSaludRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminController {

    private final ProfesionalSaludRepository profesionalRepo;
    private final PasswordEncoder passwordEncoder;

    public AdminController(ProfesionalSaludRepository profesionalRepo,
                            PasswordEncoder passwordEncoder) {
        this.profesionalRepo = profesionalRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/usuarios")
    public ResponseEntity<?> crearUsuario(@Valid @RequestBody UsuarioRequest request) {
        if (profesionalRepo.existsByUsername(request.getUsername())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username ya existe"));
        }
        if (profesionalRepo.existsByCedulaProfesional(request.getCedulaProfesional())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Cédula profesional ya registrada"));
        }

        ProfesionalSalud p = new ProfesionalSalud();
        p.setUsername(request.getUsername());
        p.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        p.setCedulaProfesional(request.getCedulaProfesional());
        p.setNombreCompleto(request.getNombreCompleto());
        p.setTipoPersonal(request.getTipoPersonal());
        p.setRol(request.getRol());
        p = profesionalRepo.save(p);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", p.getId(),
                "username", p.getUsername(),
                "rol", p.getRol(),
                "mensaje", "Usuario creado exitosamente"
        ));
    }

    @GetMapping("/usuarios")
    public ResponseEntity<List<ProfesionalSalud>> listarUsuarios() {
        return ResponseEntity.ok(profesionalRepo.findAll());
    }

    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<?> revocarUsuario(@PathVariable Long id) {
        if (!profesionalRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        profesionalRepo.deleteById(id);
        return ResponseEntity.ok(Map.of("mensaje", "Usuario revocado exitosamente"));
    }
}
