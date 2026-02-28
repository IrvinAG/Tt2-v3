package com.hce.repository;

import com.hce.entity.RegistroCripto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RegistroCriptoRepository extends JpaRepository<RegistroCripto, Long> {
    List<RegistroCripto> findByIdNotaOrderByTimestampDesc(Long idNota);
    Optional<RegistroCripto> findByTxBlockchainId(String txBlockchainId);
}
