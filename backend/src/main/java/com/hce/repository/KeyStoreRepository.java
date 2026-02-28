package com.hce.repository;

import com.hce.entity.KeyStore;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KeyStoreRepository extends JpaRepository<KeyStore, Long> {
    Optional<KeyStore> findByExpedienteIdAndActivaTrue(Long expedienteId);
}
