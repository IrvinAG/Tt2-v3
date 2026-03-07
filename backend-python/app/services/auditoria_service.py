import json

from fastapi import HTTPException
from sqlalchemy.orm import Session

from app.models.entities import RegistroCripto, NotaMedica, ProfesionalSalud
from app.schemas.schemas import AuditoriaItem, VerificacionResponse
from app.crypto.aes_gcm import decrypt_json
from app.crypto.hash_service import sha256_hash_json
from app.crypto.key_management import get_active_key


def consultar_bitacora(db: Session, expediente_id: int) -> list[AuditoriaItem]:
    registros = (
        db.query(RegistroCripto)
        .join(NotaMedica, RegistroCripto.id_nota == NotaMedica.id, isouter=True)
        .join(ProfesionalSalud, RegistroCripto.id_profesional == ProfesionalSalud.id)
        .filter(
            (NotaMedica.id_expediente == expediente_id) |
            (RegistroCripto.tipo_operacion == "ARCO_CANCELACION")
        )
        .order_by(RegistroCripto.timestamp.desc())
        .all()
    )

    result = []
    for r in registros:
        prof = db.query(ProfesionalSalud).filter(ProfesionalSalud.id == r.id_profesional).first()
        result.append(AuditoriaItem(
            id=r.id,
            idNota=r.id_nota,
            profesionalNombre=prof.nombre_completo if prof else "Desconocido",
            tipoOperacion=r.tipo_operacion,
            timestamp=r.timestamp,
            txBlockchainId=r.tx_blockchain_id,
        ))
    return result


def verificar_integridad(db: Session, nota_id: int) -> VerificacionResponse:
    nota = db.query(NotaMedica).filter(NotaMedica.id == nota_id).first()
    if not nota:
        raise HTTPException(status_code=404, detail="Nota no encontrada")

    ks = get_active_key(db, nota.id_expediente)
    if not ks:
        return VerificacionResponse(
            integridadValidada=False,
            mensaje="Clave destruida (crypto-shredding). No es posible verificar integridad."
        )

    try:
        contenido = decrypt_json(nota.contenido_cifrado, ks.clave_encoded)
        recalculated = sha256_hash_json(contenido)

        if recalculated == nota.hash_contenido:
            return VerificacionResponse(
                integridadValidada=True,
                mensaje="Integridad verificada: el hash recalculado coincide con el almacenado."
            )
        else:
            return VerificacionResponse(
                integridadValidada=False,
                mensaje="ALERTA: El hash recalculado NO coincide. Posible alteracion de datos."
            )
    except Exception as e:
        return VerificacionResponse(
            integridadValidada=False,
            mensaje=f"Error al verificar integridad: {str(e)}"
        )
