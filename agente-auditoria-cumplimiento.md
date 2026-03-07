# Agente de Auditoria y Cumplimiento Normativo

## Identificacion

| Campo | Valor |
|-------|-------|
| **Nombre** | Agente de Auditoria y Cumplimiento Normativo (AACN) |
| **Tipo** | Agente deliberativo con razonamiento basado en reglas |
| **Capa del sistema** | Capa de supervision y cumplimiento |
| **Tecnologias** | FastAPI, SQLAlchemy, SSE (Server-Sent Events), Hyperledger Fabric |

---

## Objetivo

Supervisar, verificar y asegurar que todas las operaciones del sistema HCE cumplan con la normatividad mexicana (LFPDPPP, NOM-004-SSA3-2012) y estandares internacionales (GDPR, HIPAA), proporcionando herramientas de auditoria en tiempo real, verificacion de integridad criptografica y ejecucion de derechos ARCO.

---

## Entorno de operacion

El AACN opera como capa de supervision sobre todos los demas agentes, con acceso de solo lectura a los registros de operaciones y capacidad de ejecutar acciones de cumplimiento (cancelacion ARCO).

- **Tabla `registro_cripto`**: bitacora off-chain de todas las operaciones.
- **Blockchain Fabric**: fuente de verdad inmutable para verificacion.
- **Endpoint SSE**: canal de eventos en tiempo real para monitoreo.
- **Frontend Auditor**: dashboard con bitacora y herramienta de verificacion.
- **Frontend Medico**: accion de cancelacion ARCO en la vista de expediente.

---

## Percepciones (Entradas)

| Percepcion | Origen | Descripcion |
|------------|--------|-------------|
| Consulta de bitacora | `AuditorDashboard.jsx` | Auditor solicita el historial completo de operaciones de un expediente |
| Solicitud de verificacion | `AuditorDashboard.jsx` | Auditor solicita verificar la integridad de una nota especifica |
| Evento de operacion | `RegistroCripto` (via SSE) | Notificacion en tiempo real de que se ejecuto una operacion en el sistema |
| Solicitud de cancelacion ARCO | `ExpedienteView.jsx` | Medico solicita la cancelacion de un expediente por derecho ARCO del paciente |
| Solicitud de administracion | `AdminDashboard.jsx` | Admin crea, lista o revoca usuarios del sistema |
| Conexion SSE | Cliente autenticado | Un usuario se conecta al stream de eventos para monitoreo en vivo |

---

## Acciones (Salidas)

| Accion | Destino | Descripcion |
|--------|---------|-------------|
| **Retornar bitacora** | Auditor | Lista cronologica de todas las operaciones: CREAR, LEER, MODIFICAR, ARCO_CANCELACION con profesional, timestamp y txId |
| **Verificar integridad** | Auditor | Descifra nota, recalcula SHA-256 y compara con hash almacenado on-chain. Retorna dictamen |
| **Ejecutar crypto-shredding** | PostgreSQL + Blockchain | Destruye la clave AES del expediente, registra evento ARCO_CANCELACION en blockchain |
| **Emitir eventos SSE** | Clientes conectados | Stream de `event: auditoria` con datos de nuevas operaciones en tiempo real |
| **Emitir pings SSE** | Clientes conectados | Keepalive cada 5 segundos para mantener la conexion |
| **Crear usuario** | PostgreSQL | Registra nuevo profesional con rol asignado y password BCrypt |
| **Revocar usuario** | PostgreSQL | Elimina usuario del sistema (no puede eliminarse a si mismo) |
| **Dictamen de integridad** | Auditor | Respuesta estructurada: `{idNota, hashOnChain, hashRecalculado, integridadValidada, mensaje}` |

---

## Base de conocimiento

```
Reglas del AACN:

AUDITORIA:
1. Solo ROLE_AUDITOR puede consultar la bitacora y verificar integridad.
2. La bitacora NUNCA muestra contenido clinico descifrado al auditor.
3. La verificacion de integridad descifra temporalmente para recalcular el hash,
   pero NUNCA retorna el contenido al auditor.
4. Si la clave fue destruida, la verificacion reporta imposibilidad sin error.

DERECHOS ARCO (Acceso, Rectificacion, Cancelacion, Oposicion):
5. La CANCELACION se implementa mediante Crypto-Shredding:
   destruir la clave AES hace irrecuperable todo contenido cifrado.
6. La cancelacion es IRREVERSIBLE y se registra en blockchain.
7. Solo ROLE_MEDICO puede solicitar la cancelacion ARCO.
8. Post-cancelacion: las notas siguen existiendo pero su contenido
   es criptograficamente irrecuperable.

ADMINISTRACION:
9. Solo ROLE_ADMIN puede crear, listar y revocar usuarios.
10. Un admin NO puede eliminarse a si mismo.
11. Los roles validos son: ROLE_MEDICO, ROLE_AUDITOR, ROLE_ADMIN.

SSE (Server-Sent Events):
12. El stream SSE requiere autenticacion (Bearer token).
13. Los eventos se emiten cada 5 segundos (polling a registro_cripto).
14. El stream se cierra automaticamente si el cliente se desconecta.
```

---

## Flujo de operacion

### Verificacion de integridad

```
PERCIBIR solicitud GET /api/auditoria/verificar/{notaId}
  |
  ├─ Validar rol: ROLE_AUDITOR
  ├─ Buscar nota en base de datos
  ├─ Clave activa?
  │   ├─ NO: Retornar {integridadValidada: false, "Clave destruida"}
  │   └─ SI: Continuar
  ├─ DELEGAR al ASC: descifrar contenido
  ├─ DELEGAR al ASC: recalcular SHA-256
  ├─ Comparar hash recalculado vs hash almacenado
  │   ├─ COINCIDEN: {integridadValidada: true, "Hash coincide"}
  │   └─ NO COINCIDEN: {integridadValidada: false, "ALERTA: posible alteracion"}
  └─ Retornar dictamen con hashOnChain y hashRecalculado
```

### Ejecucion de cancelacion ARCO

```
PERCIBIR solicitud POST /api/arco/cancelar/{expedienteId}
  |
  ├─ Validar rol: ROLE_MEDICO
  ├─ Verificar que el expediente existe
  ├─ DELEGAR al ASC: destruir clave (crypto-shredding)
  │   ├─ Sobreescribir clave_encoded con 32 bytes de zeros
  │   ├─ Sobreescribir index_key_encoded con 32 bytes de zeros
  │   └─ Marcar activa = False
  ├─ DELEGAR al ABI: registrar ARCO_CANCELACION en blockchain
  ├─ Persistir registro en tabla off-chain
  └─ Retornar {mensaje: "Crypto-shredding ejecutado", txBlockchainId}
```

### Stream de eventos SSE

```
PERCIBIR conexion GET /api/sse/eventos
  |
  ├─ Validar token JWT
  ├─ Inicializar timestamp de ultima consulta
  └─ LOOP cada 5 segundos:
      ├─ Consultar registro_cripto WHERE timestamp > last_checked
      ├─ Nuevos registros?
      │   ├─ SI: Emitir event: auditoria + JSON de cada registro
      │   └─ NO: Emitir event: ping (keepalive)
      ├─ Actualizar last_checked
      └─ Cliente desconectado? → Cerrar stream
```

---

## Cumplimiento normativo

### LFPDPPP (Ley Federal de Proteccion de Datos Personales)

| Principio | Implementacion |
|-----------|---------------|
| Consentimiento | Registro explicito en tabla `consentimiento` |
| Informacion | Tipo de consentimiento documentado |
| Calidad | Validacion de datos en schemas Pydantic |
| Finalidad | Roles RBAC limitan acceso segun funcion |
| Lealtad | Bitacora inmutable de todos los accesos |
| Proporcionalidad | Solo datos necesarios por rol (auditor no ve contenido) |
| Responsabilidad | Trazabilidad completa en blockchain |

### Derechos ARCO

| Derecho | Implementacion |
|---------|---------------|
| **Acceso** | `GET /api/notas/{id}` - consulta de datos personales |
| **Rectificacion** | Creacion de nueva nota con datos corregidos |
| **Cancelacion** | `POST /api/arco/cancelar/{id}` - Crypto-Shredding irreversible |
| **Oposicion** | Gestion de permisos en tabla `gestion_acceso` |

---

## Modulos implementados

| Archivo | Responsabilidad |
|---------|----------------|
| `app/services/auditoria_service.py` | Bitacora y verificacion de integridad |
| `app/services/arco_service.py` | Crypto-shredding para cancelacion ARCO |
| `app/controllers/auditoria_controller.py` | Endpoints de auditoria (ROLE_AUDITOR) |
| `app/controllers/arco_controller.py` | Endpoint de cancelacion ARCO (ROLE_MEDICO) |
| `app/controllers/admin_controller.py` | CRUD de usuarios (ROLE_ADMIN) |
| `app/controllers/sse_controller.py` | Stream de eventos en tiempo real |
| `frontend/src/components/auditor/AuditorDashboard.jsx` | Interfaz de auditoria |
| `frontend/src/components/admin/AdminDashboard.jsx` | Interfaz de administracion |

---

## Interaccion con otros agentes

| Agente | Tipo de interaccion |
|--------|-------------------|
| Agente de Seguridad | Solicita descifrado temporal para recalcular hashes; delega destruccion de claves |
| Agente de Blockchain | Consulta bitacora on-chain; registra eventos de cancelacion ARCO |
| Agente de Gestion Clinica | Supervisa las operaciones CREAR y LEER que el AGC ejecuta sobre los datos clinicos |
