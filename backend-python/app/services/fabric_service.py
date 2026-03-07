import uuid
import json
import logging
from datetime import datetime, timezone

from app.config.settings import get_settings

logger = logging.getLogger(__name__)
settings = get_settings()


def registrar_evento(tipo_operacion: str, id_nota: int | None, hash_sha256: str, id_profesional: int) -> str:
    tx_id = f"sim-tx-{uuid.uuid4().hex[:16]}"

    if settings.FABRIC_ENABLED:
        logger.info(f"Fabric TX submit: {tipo_operacion} nota={id_nota} prof={id_profesional}")
        # Here would go the real Hyperledger Fabric SDK call
    else:
        logger.info(f"Fabric SIMULATED: {tipo_operacion} nota={id_nota} hash={hash_sha256[:16]}... -> {tx_id}")

    return tx_id


def verificar_hash_on_chain(id_nota: int) -> str | None:
    if settings.FABRIC_ENABLED:
        logger.info(f"Fabric query: verificarHash nota={id_nota}")
        return None
    else:
        return None
