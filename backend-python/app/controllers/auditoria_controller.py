from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session

from app.config.database import get_db
from app.config.security import require_role
from app.models.entities import ProfesionalSalud
from app.schemas.schemas import AuditoriaItem, VerificacionResponse
from app.services.auditoria_service import consultar_bitacora, verificar_integridad

router = APIRouter(prefix="/api/auditoria", tags=["Auditoria"])


@router.get("/bitacora/{expediente_id}", response_model=list[AuditoriaItem])
def get_bitacora(
    expediente_id: int,
    db: Session = Depends(get_db),
    current_user: ProfesionalSalud = Depends(require_role("ROLE_AUDITOR")),
):
    return consultar_bitacora(db, expediente_id)


@router.get("/verificar/{nota_id}", response_model=VerificacionResponse)
def verify_integrity(
    nota_id: int,
    db: Session = Depends(get_db),
    current_user: ProfesionalSalud = Depends(require_role("ROLE_AUDITOR")),
):
    return verificar_integridad(db, nota_id)
