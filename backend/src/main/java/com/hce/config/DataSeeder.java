package com.hce.config;

import com.hce.entity.ProfesionalSalud;
import com.hce.repository.ProfesionalSaludRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seed de datos iniciales. Solo activo en perfil "dev".
 * En producción, los usuarios se crean vía el panel de administrador.
 */
@Component
@Profile("dev")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final ProfesionalSaludRepository profesionalRepo;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(ProfesionalSaludRepository profesionalRepo, PasswordEncoder passwordEncoder) {
        this.profesionalRepo = profesionalRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        log.warn("SEED: DataSeeder activo (perfil dev). NO usar en producción.");

        if (!profesionalRepo.existsByUsername("medico")) {
            ProfesionalSalud medico = new ProfesionalSalud();
            medico.setUsername("medico");
            medico.setPasswordHash(passwordEncoder.encode("Med1c0_Hce#2024"));
            medico.setCedulaProfesional("5941640");
            medico.setNombreCompleto("Juan Antonio Vargas Vera");
            medico.setTipoPersonal("Médico Tratante");
            medico.setRol("ROLE_MEDICO");
            profesionalRepo.save(medico);
            log.info("SEED: usuario 'medico' creado");
        }

        if (!profesionalRepo.existsByUsername("auditor")) {
            ProfesionalSalud auditor = new ProfesionalSalud();
            auditor.setUsername("auditor");
            auditor.setPasswordHash(passwordEncoder.encode("Aud1t0r_Hce#2024"));
            auditor.setCedulaProfesional("AUD-001");
            auditor.setNombreCompleto("Auditor Central");
            auditor.setTipoPersonal("Auditor");
            auditor.setRol("ROLE_AUDITOR");
            profesionalRepo.save(auditor);
            log.info("SEED: usuario 'auditor' creado");
        }

        if (!profesionalRepo.existsByUsername("admin")) {
            ProfesionalSalud admin = new ProfesionalSalud();
            admin.setUsername("admin");
            admin.setPasswordHash(passwordEncoder.encode("Adm1n_Hce#2024"));
            admin.setCedulaProfesional("ADM-001");
            admin.setNombreCompleto("Administrador Sistema");
            admin.setTipoPersonal("Administrador");
            admin.setRol("ROLE_ADMIN");
            profesionalRepo.save(admin);
            log.info("SEED: usuario 'admin' creado");
        }
    }
}
