# Agente de Seguridad y Criptografia

## Identificacion

| Campo | Valor |
|-------|-------|
| **Nombre** | Agente de Seguridad y Criptografia (ASC) |
| **Tipo** | Agente reactivo con estado interno |
| **Capa del sistema** | Capa transversal de seguridad |
| **Tecnologias** | AES-256-GCM, SHA-256, HMAC-SHA256, BCrypt, JWT |

---

## Objetivo

Garantizar la confidencialidad, integridad y autenticidad de toda la informacion clinica que transita y se almacena en el sistema HCE, aplicando cifrado de extremo a extremo, gestion segura de claves y control de acceso basado en tokens.

---

## Entorno de operacion

El ASC opera dentro de la capa de servicios del backend (FastAPI/Python), interceptando todas las operaciones que involucren datos sensibles. Su entorno incluye:

- **Base de datos PostgreSQL**: donde persisten los datos cifrados (`contenido_cifrado` en BYTEA) y las claves (`key_store`).
- **Tabla `key_store`**: almacen de claves AES-256 e HMAC por expediente.
- **Modulo `app/crypto/`**: implementacion de las primitivas criptograficas.
- **Middleware de autenticacion**: verificacion de tokens JWT en cada request.

---

## Percepciones (Entradas)

| Percepcion | Origen | Descripcion |
|------------|--------|-------------|
| Solicitud de cifrado | `NotaMedicaService.crearNota()` | Contenido clinico en texto plano (JSON) que debe cifrarse antes de persistirse |
| Solicitud de descifrado | `NotaMedicaService.consultarNota()` | Ciphertext + clave del expediente para recuperar el contenido original |
| Solicitud de hash | `NotaMedicaService`, `AuditoriaService` | Datos que requieren hash SHA-256 para verificacion de integridad |
| Solicitud de indice ciego | `NotaMedicaService.crearNota()` | Campo y valor que deben convertirse en token HMAC para busqueda SSE |
| Credenciales de login | `AuthController.login()` | Username y password para autenticacion |
| Token JWT | Middleware `get_current_user()` | Token Bearer en cada peticion HTTP para validar sesion |
| Solicitud de crypto-shredding | `ArcoService.ejecutarCancelacion()` | Orden de destruccion de clave para cumplimiento ARCO |

---

## Acciones (Salidas)

| Accion | Destino | Descripcion |
|--------|---------|-------------|
| **Cifrar con AES-256-GCM** | `nota_medica.contenido_cifrado` | Genera IV aleatorio de 12 bytes, cifra el JSON clinico y retorna `IV + ciphertext` como bloque unico |
| **Descifrar con AES-256-GCM** | Servicio solicitante | Separa IV del ciphertext, descifra y retorna el JSON original |
| **Generar hash SHA-256** | `nota_medica.hash_contenido` | Calcula digest del contenido para verificacion de integridad on-chain |
| **Generar indice HMAC-SHA256** | `nota_medica.indice_*` | Calcula `HMAC(campo:valor)` para busqueda sobre datos cifrados sin exponer texto plano |
| **Generar claves AES + HMAC** | `key_store` | Crea par de claves (32 bytes cada una) al crear un nuevo expediente |
| **Hash de password (BCrypt-12)** | `profesional_salud.password_hash` | Almacena password con 12 rondas de BCrypt |
| **Emitir JWT** | Response HTTP | Token firmado con HMAC-SHA256 conteniendo `sub`, `rol`, `profesionalId`, `exp` |
| **Validar JWT** | Middleware | Decodifica y valida firma, expiracion y existencia del usuario |
| **Destruir clave (Crypto-Shredding)** | `key_store` | Sobreescribe clave con ceros y marca como inactiva, haciendo irrecuperable todo contenido cifrado |

---

## Base de conocimiento

```
Reglas del ASC:
1. NUNCA almacenar contenido clinico en texto plano en la base de datos.
2. NUNCA reutilizar un IV: cada operacion de cifrado genera un IV aleatorio nuevo.
3. NUNCA transmitir claves AES fuera del servidor.
4. Las claves destruidas (activa=False) JAMAS pueden reactivarse.
5. Los tokens JWT expiran en 1 hora (3,600,000 ms).
6. Rate limiting: maximo 10 intentos de login por IP por minuto.
7. Las comparaciones de hash deben ser timing-safe (hmac.compare_digest).
8. Los passwords requieren minimo 8 caracteres y se almacenan con BCrypt-12.
```

---

## Flujo de operacion

```
PERCIBIR solicitud
  |
  ├─ Es CIFRADO?
  │   ├─ Obtener clave activa del key_store
  │   ├─ Generar IV aleatorio (12 bytes)
  │   ├─ Cifrar contenido con AES-256-GCM
  │   ├─ Calcular SHA-256 del texto plano
  │   ├─ Calcular indices HMAC para SSE
  │   └─ Retornar (IV+ciphertext, hash, indices)
  │
  ├─ Es DESCIFRADO?
  │   ├─ Verificar que clave este activa
  │   ├─ Separar IV (12 bytes) del ciphertext
  │   ├─ Descifrar con AES-256-GCM
  │   └─ Retornar JSON original
  │
  ├─ Es AUTENTICACION?
  │   ├─ Buscar usuario por username
  │   ├─ Verificar password con BCrypt (timing-safe)
  │   ├─ Generar JWT con claims del usuario
  │   └─ Retornar token
  │
  ├─ Es VALIDACION DE TOKEN?
  │   ├─ Decodificar JWT y verificar firma
  │   ├─ Verificar expiracion
  │   ├─ Cargar usuario desde DB
  │   └─ Retornar objeto usuario autenticado
  │
  └─ Es CRYPTO-SHREDDING?
      ├─ Localizar clave en key_store
      ├─ Sobreescribir bytes con zeros (32 bytes)
      ├─ Marcar activa = False
      └─ Confirmar destruccion irreversible
```

---

## Modulos implementados

| Archivo | Responsabilidad |
|---------|----------------|
| `app/crypto/aes_gcm.py` | Cifrado/descifrado AES-256-GCM con IV embebido |
| `app/crypto/hash_service.py` | SHA-256 y verificacion timing-safe |
| `app/crypto/sse_index.py` | Generacion de indices ciegos HMAC-SHA256 |
| `app/crypto/key_management.py` | Ciclo de vida de claves: crear, obtener, destruir |
| `app/config/security.py` | BCrypt, JWT (emision/validacion), RBAC |
| `app/middleware/rate_limit.py` | Limitacion de tasa en endpoints criticos |
| `app/middleware/security_headers.py` | Headers HTTP de seguridad (X-Frame-Options, CSP, etc.) |

---

## Interaccion con otros agentes

| Agente | Tipo de interaccion |
|--------|-------------------|
| Agente de Gestion Clinica | Solicita cifrado al crear notas y descifrado al consultarlas |
| Agente de Blockchain | Recibe el hash SHA-256 para registro inmutable on-chain |
| Agente de Auditoria | Solicita descifrado para recalcular hash y verificar integridad |
