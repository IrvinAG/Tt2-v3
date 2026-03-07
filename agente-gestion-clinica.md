# Agente de Gestion Clinica

## Identificacion

| Campo | Valor |
|-------|-------|
| **Nombre** | Agente de Gestion Clinica (AGC) |
| **Tipo** | Agente deliberativo basado en objetivos |
| **Capa del sistema** | Capa de logica de negocio |
| **Tecnologias** | FastAPI, SQLAlchemy, PostgreSQL, React (frontend) |

---

## Objetivo

Gestionar el ciclo de vida completo de los expedientes clinicos electronicos, desde el registro de pacientes hasta la creacion, consulta y busqueda de notas medicas cifradas, asegurando que cada operacion cumpla con los flujos clinicos establecidos por la NOM-004-SSA3-2012 y las normas de medicina tradicional china.

---

## Entorno de operacion

El AGC opera como el nucleo de la logica de negocio, coordinando las interacciones entre el frontend React, la base de datos PostgreSQL y los demas agentes del sistema.

- **API REST**: endpoints `/api/pacientes`, `/api/notas`, `/api/buscar`, `/api/consentimiento`.
- **Base de datos**: tablas `paciente`, `expediente_clinico`, `nota_medica`, `consentimiento`.
- **Frontend React**: componentes `CrearPaciente`, `CrearNota`, `ExpedienteView`, `BusquedaSSE`.
- **Servicios**: `expediente_service.py`, `nota_service.py`.

---

## Percepciones (Entradas)

| Percepcion | Origen | Descripcion |
|------------|--------|-------------|
| Registro de paciente | Frontend `CrearPaciente.jsx` | Datos demograficos: CURP, nombre, fecha nacimiento, sexo, domicilio, telefono, ocupacion, establecimiento |
| Creacion de nota medica | Frontend `CrearNota.jsx` | Contenido clinico estructurado: somatometria, padecimiento actual, diagnosticos (CIE-10 occidental + MTCH), plan terapeutico con puntos de acupuntura |
| Consulta de nota | Frontend `ExpedienteView.jsx` | Solicitud de descifrado y visualizacion de una nota especifica |
| Listado de notas | Frontend `ExpedienteView.jsx` | Solicitud de metadatos de todas las notas de un expediente (sin descifrar) |
| Busqueda SSE | Frontend `BusquedaSSE.jsx` | Campo de busqueda (nombre_paciente, cie10, tipo_nota) + termino + expedienteId |
| Registro de consentimiento | Frontend `CrearPaciente.jsx` | Tipo de consentimiento asociado a un paciente |
| Listado de pacientes | Frontend `MedicoDashboard.jsx` | Solicitud de todos los pacientes registrados |

---

## Acciones (Salidas)

| Accion | Destino | Descripcion |
|--------|---------|-------------|
| **Crear paciente + expediente** | PostgreSQL | Persiste datos demograficos, crea expediente clinico y genera par de claves criptograficas |
| **Crear nota cifrada** | PostgreSQL + Blockchain | Cifra contenido con AES-256-GCM, calcula hash e indices SSE, persiste y registra en blockchain |
| **Descifrar y retornar nota** | Frontend | Recupera ciphertext, descifra con clave activa, registra evento LEER y retorna JSON |
| **Listar notas (metadatos)** | Frontend | Retorna id, tipo, fecha y txBlockchainId sin descifrar el contenido |
| **Buscar por indice ciego** | Frontend | Calcula HMAC del termino de busqueda, busca coincidencias en indices ciegos y retorna resultados |
| **Registrar consentimiento** | PostgreSQL | Asocia un consentimiento informado al paciente |
| **Retornar error clinico** | Frontend | Mensajes de error en formato `{error: msg}` comprensibles para el profesional |

---

## Base de conocimiento

```
Reglas del AGC:
1. Todo paciente DEBE tener un CURP unico.
2. Al crear un paciente, se crea automaticamente un expediente clinico y un par de claves.
3. El contenido clinico NUNCA se almacena en texto plano; siempre se delega al ASC para cifrado.
4. Solo profesionales con ROLE_MEDICO pueden crear pacientes, notas y buscar.
5. Las notas se listan sin descifrar (solo metadatos) para evitar descifrados innecesarios.
6. Cada consulta de nota genera un evento LEER registrado en blockchain.
7. La busqueda SSE opera sobre indices ciegos: el termino NUNCA llega a la base de datos en texto plano.
8. Si la clave del expediente fue destruida (crypto-shredding), las notas son irrecuperables.
```

---

## Flujo de operacion

### Crear paciente con expediente

```
PERCIBIR solicitud POST /api/pacientes
  |
  ├─ Validar CURP no duplicado
  ├─ Persistir datos del paciente
  ├─ Crear expediente clinico
  ├─ DELEGAR al ASC: generar claves AES-256 + HMAC
  ├─ Persistir claves en key_store
  └─ Retornar {pacienteId, expedienteId, mensaje}
```

### Crear nota medica

```
PERCIBIR solicitud POST /api/notas
  |
  ├─ Verificar que el expediente existe
  ├─ Verificar que la clave esta activa
  ├─ DELEGAR al ASC:
  │   ├─ Cifrar contenidoClinico con AES-256-GCM
  │   ├─ Calcular hash SHA-256 del contenido
  │   └─ Calcular indices HMAC para SSE
  ├─ Persistir nota cifrada con metadatos
  ├─ DELEGAR al ABI: registrar evento CREAR en blockchain
  ├─ Persistir registro en tabla off-chain
  └─ Retornar nota con contenido descifrado + hash + txId
```

### Busqueda por Searchable Symmetric Encryption

```
PERCIBIR solicitud GET /api/buscar?campo=X&termino=Y&expedienteId=Z
  |
  ├─ Obtener clave HMAC del expediente
  ├─ DELEGAR al ASC: calcular HMAC(campo:termino)
  ├─ Buscar en DB: WHERE indice_X = token_HMAC
  └─ Retornar metadatos de notas coincidentes (sin descifrar)
```

---

## Modelo de datos clinicos

### Estructura del contenido clinico (JSON)

```json
{
  "somatometria": {
    "peso_kg": 70,
    "talla_cm": 175,
    "tension_arterial": "120/80"
  },
  "padecimiento_actual": {
    "sintomas": ["dolor lumbar", "fatiga"],
    "observaciones": "Paciente refiere dolor de 2 semanas"
  },
  "diagnosticos": {
    "occidental": [
      {"cie10": "M54.5", "desc": "Dolor lumbar bajo"}
    ],
    "mtch": [
      {"cie10": "R53", "desc": "Estancamiento de Qi de Higado"}
    ],
    "principio_tratamiento": "Mover Qi y eliminar estancamiento"
  },
  "plan_terapeutico": {
    "puntos_principales": ["H14", "VB34", "H3"],
    "puntos_secundarios": ["Ren6", "E36"]
  }
}
```

---

## Modulos implementados

| Archivo | Responsabilidad |
|---------|----------------|
| `app/services/expediente_service.py` | Crear paciente + expediente, listar, obtener |
| `app/services/nota_service.py` | CRUD de notas cifradas, busqueda SSE |
| `app/controllers/paciente_controller.py` | Endpoints REST de pacientes |
| `app/controllers/nota_controller.py` | Endpoints REST de notas medicas |
| `app/controllers/busqueda_controller.py` | Endpoint de busqueda SSE |
| `app/controllers/consentimiento_controller.py` | Endpoints de consentimiento |
| `app/schemas/schemas.py` | Validacion de entrada/salida con Pydantic |
| `frontend/src/components/medico/` | Interfaz de usuario para medicos |

---

## Interaccion con otros agentes

| Agente | Tipo de interaccion |
|--------|-------------------|
| Agente de Seguridad | Delega cifrado, descifrado, hashing e indexacion HMAC |
| Agente de Blockchain | Delega registro de eventos CREAR y LEER en la cadena |
| Agente de Auditoria | Las notas creadas y leidas son insumo para la bitacora de auditoria |
