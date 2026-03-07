from fastapi import HTTPException
from sqlalchemy.orm import Session

from app.models.entities import ExpedienteClinico, NotaMedica, RegistroCripto
from app.crypto.key_management import shred_key
from app.services.fabric_service import registrar_evento


def ejecutar_cancelacion(db: Session, expediente_id: int, profesional_id: int) -> dict:
    expediente = db.query(ExpedienteClinico).filter(ExpedienteClinico.id == expediente_id).first()
    if not expediente:
        raise HTTPException(status_code=404, detail="Expediente no encontrado")

    success = shred_key(db, expediente_id)
    if not success:
        raise HTTPException(status_code=400, detail="No se encontro clave para este expediente")

    tx_id = registrar_evento("ARCO_CANCELACION", None, "", profesional_id)

    first_nota = db.query(NotaMedica).filter(NotaMedica.id_expediente == expediente_id).first()
    registro = RegistroCripto(
        id_nota=first_nota.id if first_nota else 0,
        id_profesional=profesional_id,
        hash_nota="ARCO_CANCELACION_CRYPTO_SHREDDING",
        tipo_operacion="ARCO_CANCELACION",
        tx_blockchain_id=tx_id,
    )
    db.add(registro)
    db.commit()

    return {
        "mensaje": "Crypto-shredding ejecutado. Todos los datos cifrados de este expediente son ahora irrecuperables.",
        "txBlockchainId": tx_id,
    }
