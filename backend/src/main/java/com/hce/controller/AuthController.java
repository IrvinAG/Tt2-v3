package com.hce.controller;

import com.hce.config.JwtService;
import com.hce.dto.LoginRequest;
import com.hce.dto.LoginResponse;
import com.hce.entity.ProfesionalSalud;
import com.hce.repository.ProfesionalSaludRepository;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final ProfesionalSaludRepository profesionalRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(ProfesionalSaludRepository profesionalRepo,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService) {
        this.profesionalRepo = profesionalRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        Optional<ProfesionalSalud> optProfesional = profesionalRepo.findByUsername(request.getUsername());

        if (optProfesional.isEmpty()) {
            // Perform a dummy hash check to prevent timing-based user enumeration
            passwordEncoder.matches(request.getPassword(), "$2a$12$dummyHashToPreventTimingAttackOnUserEnumeration00000000");
            log.warn("AUTH_FAIL: intento de login con usuario inexistente: {}", request.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales inválidas"));
        }

        ProfesionalSalud profesional = optProfesional.get();

        if (!passwordEncoder.matches(request.getPassword(), profesional.getPasswordHash())) {
            log.warn("AUTH_FAIL: contraseña incorrecta para usuario: {}", request.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales inválidas"));
        }

        log.info("AUTH_OK: login exitoso para usuario: {} (rol: {})", request.getUsername(), profesional.getRol());

        String token = jwtService.generateToken(
                profesional.getUsername(),
                profesional.getRol(),
                profesional.getId());

        return ResponseEntity.ok(new LoginResponse(
                token, profesional.getRol(),
                profesional.getNombreCompleto(),
                profesional.getId()));
    }
}
