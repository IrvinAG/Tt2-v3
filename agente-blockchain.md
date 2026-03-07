# Agente de Blockchain e Inmutabilidad

## Identificacion

| Campo | Valor |
|-------|-------|
| **Nombre** | Agente de Blockchain e Inmutabilidad (ABI) |
| **Tipo** | Agente reactivo basado en eventos |
| **Capa del sistema** | Capa de persistencia distribuida |
| **Tecnologias** | Hyperledger Fabric 2.5.3, Chaincode Java, PostgreSQL (mirror off-chain) |

---

## Objetivo

Mantener un registro inmutable y verificable de todas las operaciones realizadas sobre los expedientes clinicos, garantizando la trazabilidad completa de accesos, creaciones, modificaciones y cancelaciones ARCO mediante una cadena de bloques permisionada.

---

## Entorno de operacion

El ABI opera como intermediario entre la logica de negocio del backend y la red de Hyperledger Fabric. Adicionalmente mantiene un espejo off-chain en PostgreSQL para consultas rapidas.

- **Red Hyperledger Fabric**: red permisionada con organizaciones (Medicos, Auditores, Admin).
- **Chaincode `HceChaincode.java`**: contrato inteligente desplegado en los peers.
- **Tabla `registro_cripto`**: espejo off-chain para consultas de auditoria sin acceder a la blockchain.
- **Servicio `fabric_service.py`**: modulo que abstrae la comunicacion con Fabric o simula transacciones.

---

## Percepciones (Entradas)

| Percepcion | Origen | Descripcion |
|------------|--------|-------------|
| Evento CREAR | `NotaMedicaService.crearNota()` | Se creo una nueva nota medica cifrada; requiere registro del hash en la cadena |
| Evento LEER | `NotaMedicaService.consultarNota()` | Un profesional accedio a una nota; debe registrarse para auditoria |
| Evento MODIFICAR | `NotaMedicaService` (futuro) | Una nota fue actualizada; el nuevo hash debe registrarse |
| Evento ARCO_CANCELACION | `ArcoService.ejecutarCancelacion()` | Se ejecuto crypto-shredding; debe quedar registrado permanentemente |
| Solicitud de verificacion | `AuditoriaService.verificarIntegridad()` | Un auditor solicita comparar el hash on-chain con el recalculado |
| Solicitud de bitacora | `AuditoriaService.consultarBitacora()` | Consulta del historial completo de operaciones sobre un expediente |

---

## Acciones (Salidas)

| Accion | Destino | Descripcion |
|--------|---------|-------------|
| **Registrar transaccion CREAR** | Fabric + `registro_cripto` | Almacena `NOTA_{id}` con hash SHA-256, timestamp y txId en el world state |
| **Registrar transaccion LEER** | Fabric + `registro_cripto` | Registra `LECTURA_{id}_{epoch}` como evento de acceso auditable |
| **Registrar transaccion ARCO** | Fabric + `registro_cripto` | Almacena `ARCO_{expedienteId}_{epoch}` como evento de cancelacion irreversible |
| **Consultar hash on-chain** | Auditor | Retorna el hash almacenado en Fabric para comparacion con el off-chain |
| **Consultar historial** | Auditor | Retorna la cadena completa de modificaciones de una nota usando `getHistoryForKey()` |
| **Generar TX ID** | Servicio solicitante | Retorna identificador unico de transaccion (`sim-tx-*` en modo simulado) |

---

## Base de conocimiento

```
Reglas del ABI:
1. TODA operacion sobre datos clinicos DEBE registrarse en la blockchain.
2. Los registros en Fabric son INMUTABLES: no pueden eliminarse ni modificarse.
3. Solo profesionales con OU=Medico pueden ejecutar registrarNota y registrarConsulta.
4. Solo profesionales con OU=Auditor pueden ejecutar verificarHash y consultarBitacora.
5. Solo OU=Medico o OU=Admin pueden ejecutar registrarCancelacionArco.
6. En modo simulado (FABRIC_ENABLED=False), se generan TX IDs ficticios y se registra
   unicamente en la tabla off-chain registro_cripto.
7. El espejo off-chain SIEMPRE se actualiza, independientemente del estado de Fabric.
8. Cada TX ID debe ser UNICO (constraint UNIQUE en registro_cripto.tx_blockchain_id).
```

---

## Flujo de operacion

```
PERCIBIR evento del servicio
  |
  ├─ Determinar tipo de operacion
  │   ├─ CREAR: hash + idNota + idProfesional
  │   ├─ LEER: idNota + idProfesional
  │   ├─ MODIFICAR: nuevo hash + idNota + idProfesional
  │   └─ ARCO_CANCELACION: idExpediente + idProfesional
  |
  ├─ FABRIC_ENABLED = True?
  │   ├─ SI: Enviar transaccion a Hyperledger Fabric
  │   │       ├─ Validar identidad X.509 del submitter
  │   │       ├─ Ejecutar chaincode correspondiente
  │   │       ├─ Obtener TX ID del commit
  │   │       └─ Registrar en tabla off-chain con TX ID real
  │   │
  │   └─ NO: Modo simulado
  │           ├─ Generar TX ID simulado (sim-tx-{uuid})
  │           └─ Registrar en tabla off-chain con TX ID simulado
  |
  └─ Retornar TX ID al servicio solicitante
```

---

## Chaincode - Transacciones del contrato inteligente

### Transacciones de escritura (@Transaction SUBMIT)

```
registrarNota(ctx, idNota, hashSHA256, idProfesional, feaFirma)
  ├─ Validar: ctx.clientIdentity.getAttributeValue("ou") == "Medico"
  ├─ Crear asset: NOTA_{idNota}
  ├─ Almacenar: { hash, timestamp, txId, idProfesional }
  └─ Retornar: txId

registrarConsulta(ctx, idNota, idProfesional)
  ├─ Crear evento: LECTURA_{idNota}_{epoch}
  └─ Almacenar: { timestamp, idProfesional }

registrarCancelacionArco(ctx, idExpediente, idProfesional)
  ├─ Validar: ou == "Medico" OR ou == "Admin"
  ├─ Crear evento: ARCO_{idExpediente}_{epoch}
  └─ Almacenar: { timestamp, idProfesional, tipo: "CRYPTO_SHREDDING" }
```

### Transacciones de lectura (@Transaction EVALUATE)

```
verificarHash(ctx, idNota)
  ├─ Validar: ou == "Auditor"
  ├─ Leer asset: NOTA_{idNota}
  └─ Retornar: hashAlmacenado

consultarBitacora(ctx, idNota)
  ├─ Validar: ou == "Auditor"
  ├─ getHistoryForKey("NOTA_{idNota}")
  └─ Retornar: lista de todas las versiones con timestamps
```

---

## Modulos implementados

| Archivo | Responsabilidad |
|---------|----------------|
| `app/services/fabric_service.py` | Abstraccion de comunicacion con Fabric (real o simulada) |
| `app/models/entities.py` → `RegistroCripto` | Modelo del espejo off-chain |
| `chaincode/src/.../HceChaincode.java` | Contrato inteligente de Hyperledger Fabric |

---

## Interaccion con otros agentes

| Agente | Tipo de interaccion |
|--------|-------------------|
| Agente de Gestion Clinica | Emite eventos CREAR/LEER que el ABI registra en la cadena |
| Agente de Seguridad | Provee el hash SHA-256 que se almacena on-chain |
| Agente de Auditoria | Consulta la bitacora y solicita verificacion de hashes |
