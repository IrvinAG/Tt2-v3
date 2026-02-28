package com.hce.service;

import com.hce.entity.RegistroCripto;
import com.hce.repository.RegistroCriptoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Servicio de integración con Hyperledger Fabric.
 *
 * En modo desarrollo (sin red Fabric activa), simula las transacciones
 * almacenando registros en la tabla registro_cripto como espejo off-chain.
 *
 * En producción, este servicio usa el Fabric Gateway SDK para submit/evaluate
 * transacciones contra el chaincode desplegado.
 */
@Service
public class FabricService {

    private static final Logger log = LoggerFactory.getLogger(FabricService.class);
    private final RegistroCriptoRepository registroCriptoRepository;

    // Flag para modo desarrollo sin Fabric
    private final boolean fabricEnabled;

    public FabricService(RegistroCriptoRepository registroCriptoRepository) {
        this.registroCriptoRepository = registroCriptoRepository;
        // En desarrollo, Fabric puede no estar disponible
        this.fabricEnabled = false; // Cambiar a true cuando la red Fabric esté activa
    }

    /**
     * Registra un evento en blockchain (o simula si Fabric no está activo).
     */
    public String registrarEvento(Long idNota, Long idProfesional, String hash,
                                   String feaFirma, String tipoOperacion) {
        String txId;

        if (fabricEnabled) {
            txId = submitToFabric(idNota, idProfesional, hash, feaFirma, tipoOperacion);
        } else {
            // Simulación: generar TX ID único
            txId = "TX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            String hashPreview = hash.length() > 16 ? hash.substring(0, 16) + "..." : hash;
            log.info("FABRIC-SIM: {} nota={} profesional={} hash={} tx={}",
                    tipoOperacion, idNota, idProfesional, hashPreview, txId);
        }

        // Siempre guardar espejo off-chain
        RegistroCripto registro = new RegistroCripto();
        registro.setIdNota(idNota);
        registro.setIdProfesional(idProfesional);
        registro.setHashNota(hash);
        registro.setFeaFirma(feaFirma);
        registro.setTxBlockchainId(txId);
        registro.setTipoOperacion(tipoOperacion);
        registro.setTimestamp(LocalDateTime.now());
        registroCriptoRepository.save(registro);

        return txId;
    }

    /**
     * Consulta la bitácora de un expediente.
     */
    public List<RegistroCripto> consultarBitacora(Long idNota) {
        return registroCriptoRepository.findByIdNotaOrderByTimestampDesc(idNota);
    }

    /**
     * Obtiene el hash almacenado on-chain para verificación.
     */
    public String obtenerHashOnChain(Long idNota) {
        List<RegistroCripto> registros = registroCriptoRepository.findByIdNotaOrderByTimestampDesc(idNota);
        return registros.stream()
                .filter(r -> "CREAR".equals(r.getTipoOperacion()) || "MODIFICAR".equals(r.getTipoOperacion()))
                .findFirst()
                .map(RegistroCripto::getHashNota)
                .orElse(null);
    }

    /**
     * Submit real a Hyperledger Fabric vía Gateway SDK.
     * Se activará cuando la red Fabric esté configurada.
     */
    private String submitToFabric(Long idNota, Long idProfesional, String hash,
                                   String feaFirma, String tipoOperacion) {
        // TODO: Implementar con Fabric Gateway SDK
        // Contract contract = gateway.getNetwork("hce-channel").getContract("hce-chaincode");
        // byte[] result = contract.submitTransaction("registrarNota", ...);
        // return new String(result);
        throw new UnsupportedOperationException("Fabric Gateway no configurado aún");
    }
}
