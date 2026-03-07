import json

from fastapi import HTTPException
from sqlalchemy.orm import Session

from app.models.entities import NotaMedica, RegistroCripto, ExpedienteClinico
from app.schemas.schemas import NotaCreate, NotaResponse, NotaListItem
from app.crypto.aes_gcm import encrypt_json, decrypt_json
from app.crypto.hash_service import sha256_hash_json
from app.crypto.sse_index import compute_blind_index
from app.crypto.key_management import get_active_key
from app.services.fabric_service import registrar_evento


def crear_nota(db: Session, data: NotaCreate, profesional_id: int) -> NotaResponse:
    expediente = db.query(ExpedienteClinico).filter(ExpedienteClinico.id == data.expedienteId).first()
    if not expediente:
        raise HTTPException(status_code=404, detail="Expediente no encontrado")

    ks = get_active_key(db, data.expedienteId)
    if not ks:
        raise HTTPException(status_code=400, detail="No hay clave activa para este expediente (posible crypto-shredding)")

    content_hash = sha256_hash_json(data.contenidoClinico)
    ciphertext = encrypt_json(data.contenidoClinico, ks.clave_encoded)

    indice_nombre = None
    indice_cie10 = None
    indice_tipo_nota = compute_blind_index("tipo_nota", data.tipoNota, ks.index_key_encoded)

    if data.nombrePaciente:
        indice_nombre = compute_blind_index("nombre_paciente", data.nombrePaciente, ks.index_key_encoded)

    if data.cie10Principal:
        indice_cie10 = compute_blind_index("cie10", data.cie10Principal, ks.index_key_encoded)
    elif "diagnosticos" in data.contenidoClinico and "occidental" in data.contenidoClinico["diagnosticos"]:
        diags = data.contenidoClinico["diagnosticos"]["occidental"]
        if diags and len(diags) > 0:
            indice_cie10 = compute_blind_index("cie10", diags[0].get("cie10", ""), ks.index_key_encoded)

    nota = NotaMedica(
        id_expediente=data.expedienteId,
        tipo_nota=data.tipoNota,
        contenido_cifrado=ciphertext,
        hash_contenido=content_hash,
        indice_nombre=indice_nombre,
        indice_cie10=indice_cie10,
        indice_tipo_nota=indice_tipo_nota,
    )
    db.add(nota)
    db.flush()

    tx_id = registrar_evento("CREAR", nota.id, content_hash, profesional_id)
    nota.tx_blockchain_id = tx_id

    registro = RegistroCripto(
        id_nota=nota.id,
        id_profesional=profesional_id,
        hash_nota=content_hash,
        tipo_operacion="CREAR",
        tx_blockchain_id=tx_id,
    )
    db.add(registro)
    db.commit()

    return NotaResponse(
        id=nota.id,
        expedienteId=nota.id_expediente,
        tipoNota=nota.tipo_nota,
        fechaHoraRegistro=nota.fecha_hora_registro,
        contenidoClinico=data.contenidoClinico,
        hashContenido=nota.hash_contenido,
        txBlockchainId=nota.tx_blockchain_id,
    )


def consultar_nota(db: Session, nota_id: int, profesional_id: int) -> NotaResponse:
    nota = db.query(NotaMedica).filter(NotaMedica.id == nota_id).first()
    if not nota:
        raise HTTPException(status_code=404, detail="Nota no encontrada")

    ks = get_active_key(db, nota.id_expediente)
    if not ks:
        raise HTTPException(status_code=400, detail="Clave destruida (crypto-shredding). Contenido irrecuperable.")

    contenido = decrypt_json(nota.contenido_cifrado, ks.clave_encoded)

    tx_id = registrar_evento("LEER", nota.id, nota.hash_contenido, profesional_id)
    registro = RegistroCripto(
        id_nota=nota.id,
        id_profesional=profesional_id,
        hash_nota=nota.hash_contenido,
        tipo_operacion="LEER",
        tx_blockchain_id=tx_id,
    )
    db.add(registro)
    db.commit()

    return NotaResponse(
        id=nota.id,
        expedienteId=nota.id_expediente,
        tipoNota=nota.tipo_nota,
        fechaHoraRegistro=nota.fecha_hora_registro,
        contenidoClinico=contenido,
        hashContenido=nota.hash_contenido,
        txBlockchainId=nota.tx_blockchain_id,
    )


def listar_notas_expediente(db: Session, expediente_id: int) -> list[NotaListItem]:
    notas = db.query(NotaMedica).filter(NotaMedica.id_expediente == expediente_id).order_by(NotaMedica.fecha_hora_registro.desc()).all()
    return [
        NotaListItem(
            id=n.id,
            tipoNota=n.tipo_nota,
            fechaHoraRegistro=n.fecha_hora_registro,
            txBlockchainId=n.tx_blockchain_id,
        )
        for n in notas
    ]


def buscar_por_sse(db: Session, campo: str, termino: str, expediente_id: int) -> list[NotaListItem]:
    ks = get_active_key(db, expediente_id)
    if not ks:
        raise HTTPException(status_code=400, detail="Clave destruida para este expediente")

    token = compute_blind_index(campo, termino, ks.index_key_encoded)

    field_map = {
        "nombre_paciente": NotaMedica.indice_nombre,
        "cie10": NotaMedica.indice_cie10,
        "tipo_nota": NotaMedica.indice_tipo_nota,
    }
    column = field_map.get(campo)
    if column is None:
        raise HTTPException(status_code=400, detail=f"Campo de busqueda no soportado: {campo}")

    notas = db.query(NotaMedica).filter(
        NotaMedica.id_expediente == expediente_id,
        column == token
    ).order_by(NotaMedica.fecha_hora_registro.desc()).all()

    return [
        NotaListItem(
            id=n.id,
            tipoNota=n.tipo_nota,
            fechaHoraRegistro=n.fecha_hora_registro,
            txBlockchainId=n.tx_blockchain_id,
        )
        for n in notas
    ]
