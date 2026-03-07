from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session

from app.config.database import get_db
from app.config.security import require_role
from app.models.entities import ProfesionalSalud
from app.services.arco_service import ejecutar_cancelacion

router = APIRouter(prefix="/api/arco", tags=["ARCO"])


@router.post("/cancelar/{expediente_id}")
def cancel_arco(
    expediente_id: int,
    db: Session = Depends(get_db),
    current_user: ProfesionalSalud = Depends(require_role("ROLE_MEDICO")),
):
    return ejecutar_cancelacion(db, expediente_id, current_user.id)
