import asyncio
import json
import logging
from datetime import datetime, timezone

from fastapi import APIRouter, Depends, Request
from sse_starlette.sse import EventSourceResponse
from sqlalchemy.orm import Session

from app.config.database import get_db
from app.config.security import get_current_user
from app.models.entities import ProfesionalSalud, RegistroCripto

logger = logging.getLogger(__name__)

router = APIRouter(prefix="/api/sse", tags=["Server-Sent Events"])

_last_checked: dict[int, datetime] = {}


async def _event_generator(request: Request, user_id: int, db_factory):
    _last_checked[user_id] = datetime.now(timezone.utc)

    while True:
        if await request.is_disconnected():
            logger.info(f"SSE client disconnected: user={user_id}")
            break

        db = next(db_factory())
        try:
            since = _last_checked.get(user_id, datetime.now(timezone.utc))
            nuevos = (
                db.query(RegistroCripto)
                .filter(RegistroCripto.timestamp > since)
                .order_by(RegistroCripto.timestamp.asc())
                .all()
            )

            if nuevos:
                _last_checked[user_id] = nuevos[-1].timestamp
                for r in nuevos:
                    data = {
                        "id": r.id,
                        "tipoOperacion": r.tipo_operacion,
                        "idNota": r.id_nota,
                        "timestamp": r.timestamp.isoformat(),
                        "txBlockchainId": r.tx_blockchain_id,
                    }
                    yield {
                        "event": "auditoria",
                        "data": json.dumps(data, ensure_ascii=False),
                    }
            else:
                yield {"event": "ping", "data": ""}
        finally:
            db.close()

        await asyncio.sleep(5)


@router.get("/eventos")
async def sse_eventos(
    request: Request,
    current_user: ProfesionalSalud = Depends(get_current_user),
):
    from app.config.database import get_db as db_factory
    return EventSourceResponse(
        _event_generator(request, current_user.id, db_factory)
    )
