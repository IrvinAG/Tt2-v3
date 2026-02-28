package com.hce.chaincode;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.hyperledger.fabric.contract.Context;
import org.hyperledger.fabric.contract.ContractInterface;
import org.hyperledger.fabric.contract.annotation.*;
import org.hyperledger.fabric.shim.ChaincodeException;
import org.hyperledger.fabric.shim.ledger.KeyModification;
import org.hyperledger.fabric.shim.ledger.QueryResultsIterator;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Contract(
    name = "HceChaincode",
    info = @Info(
        title = "HCE Blockchain Contract",
        description = "Smart contract para registro inmutable de eventos clinicos",
        version = "1.0.0"
    )
)
@Default
public class HceChaincode implements ContractInterface {

    private final Gson gson = new Gson();

    /**
     * Registra el hash de una nota médica en el ledger.
     * Solo OU=Medico puede invocar esta función.
     */
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public String registrarNota(Context ctx, String idNota, String hashSHA256,
                                 String idProfesional, String feaFirma) {
        validateRole(ctx, "Medico");

        String key = "NOTA_" + idNota;

        // Verificar que no exista ya (primera creación)
        byte[] existing = ctx.getStub().getState(key.getBytes());
        String tipoOperacion = (existing != null && existing.length > 0) ? "MODIFICAR" : "CREAR";

        JsonObject registro = new JsonObject();
        registro.addProperty("idNota", idNota);
        registro.addProperty("hashSHA256", hashSHA256);
        registro.addProperty("idProfesional", idProfesional);
        registro.addProperty("feaFirma", feaFirma);
        registro.addProperty("tipoOperacion", tipoOperacion);
        registro.addProperty("timestamp", Instant.now().toString());

        // Obtener TX ID
        String txId = ctx.getStub().getTxId();
        registro.addProperty("txId", txId);

        ctx.getStub().putStringState(key, registro.toString());

        // Emitir evento
        ctx.getStub().setEvent("NotaRegistrada",
                registro.toString().getBytes());

        return txId;
    }

    /**
     * Registra un evento de consulta/lectura en el ledger.
     */
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public String registrarConsulta(Context ctx, String idNota, String idProfesional) {
        // Cualquier rol autorizado puede registrar lectura
        String key = "LECTURA_" + idNota + "_" + Instant.now().toEpochMilli();

        JsonObject registro = new JsonObject();
        registro.addProperty("idNota", idNota);
        registro.addProperty("idProfesional", idProfesional);
        registro.addProperty("tipoOperacion", "LEER");
        registro.addProperty("timestamp", Instant.now().toString());

        String txId = ctx.getStub().getTxId();
        registro.addProperty("txId", txId);

        ctx.getStub().putStringState(key, registro.toString());
        return txId;
    }

    /**
     * Registra un evento de Crypto-Shredding (cancelación ARCO).
     * Solo OU=Medico o OU=Admin puede invocar.
     */
    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public String registrarCancelacionArco(Context ctx, String idExpediente,
                                            String idProfesional) {
        String callerOU = getCallerOU(ctx);
        if (!"Medico".equals(callerOU) && !"Admin".equals(callerOU)) {
            throw new ChaincodeException("Acceso denegado. Solo Medico o Admin pueden cancelar expedientes.",
                    "UNAUTHORIZED");
        }

        String key = "ARCO_" + idExpediente + "_" + Instant.now().toEpochMilli();

        JsonObject registro = new JsonObject();
        registro.addProperty("idExpediente", idExpediente);
        registro.addProperty("idProfesional", idProfesional);
        registro.addProperty("tipoOperacion", "ARCO_CANCELACION");
        registro.addProperty("timestamp", Instant.now().toString());
        registro.addProperty("detalle", "Crypto-Shredding ejecutado. Clave AES destruida.");

        String txId = ctx.getStub().getTxId();
        registro.addProperty("txId", txId);

        ctx.getStub().putStringState(key, registro.toString());

        ctx.getStub().setEvent("ArcoCancelacion",
                registro.toString().getBytes());

        return txId;
    }

    /**
     * Retorna el hash almacenado on-chain para verificación de integridad.
     * Solo OU=Auditor puede invocar.
     */
    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String verificarHash(Context ctx, String idNota) {
        validateRole(ctx, "Auditor");

        String key = "NOTA_" + idNota;
        byte[] data = ctx.getStub().getState(key.getBytes());

        if (data == null || data.length == 0) {
            throw new ChaincodeException("Nota no encontrada en el ledger: " + idNota,
                    "NOT_FOUND");
        }

        return new String(data);
    }

    /**
     * Consulta la bitácora de una nota (historial de modificaciones).
     * Solo OU=Auditor puede invocar.
     */
    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String consultarBitacora(Context ctx, String idNota) {
        validateRole(ctx, "Auditor");

        String key = "NOTA_" + idNota;
        QueryResultsIterator<KeyModification> history = ctx.getStub().getHistoryForKey(key);

        List<JsonObject> registros = new ArrayList<>();
        for (KeyModification mod : history) {
            JsonObject entry = new JsonObject();
            entry.addProperty("txId", mod.getTxId());
            entry.addProperty("timestamp", mod.getTimestamp().toString());
            entry.addProperty("isDelete", mod.isDeleted());
            entry.addProperty("value", mod.getStringValue());
            registros.add(entry);
        }

        return gson.toJson(registros);
    }

    /**
     * Valida que el caller tenga el rol (OU) esperado.
     */
    private void validateRole(Context ctx, String expectedOU) {
        String callerOU = getCallerOU(ctx);
        if (!expectedOU.equals(callerOU)) {
            throw new ChaincodeException(
                    "Acceso denegado. Se requiere OU=" + expectedOU + ", pero el caller tiene OU=" + callerOU,
                    "UNAUTHORIZED");
        }
    }

    /**
     * Extrae el atributo OU del certificado X.509 del caller.
     */
    private String getCallerOU(Context ctx) {
        // En producción, extraer de ctx.getClientIdentity().getAttributeValue("hf.Affiliation")
        // o del certificado X.509 directamente.
        try {
            String mspId = ctx.getClientIdentity().getMSPID();
            // Mapeo de MSP a OU para la red de pruebas
            if (mspId.contains("Clinica") || mspId.contains("Org1")) {
                return "Medico";
            } else if (mspId.contains("Auditoria") || mspId.contains("Org2")) {
                return "Auditor";
            }
            // Intentar obtener atributo hf.Type o custom
            String attrValue = ctx.getClientIdentity().getAttributeValue("hf.Type");
            if (attrValue != null) {
                return attrValue;
            }
        } catch (Exception e) {
            // Fallback para desarrollo
        }
        return "Unknown";
    }
}
