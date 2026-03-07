from fastapi import APIRouter, Depends, Query
from sqlalchemy.orm import Session

from app.config.database import get_db
from app.config.security import require_role
from app.models.entities import ProfesionalSalud
from app.schemas.schemas import NotaListItem
from app.services.nota_service import buscar_por_sse

router = APIRouter(prefix="/api/buscar", tags=["Busqueda SSE"])


@router.get("", response_model=list[NotaListItem])
def search_sse(
    campo: str = Query(..., description="Campo de busqueda: nombre_paciente, cie10, tipo_nota"),
    termino: str = Query(..., description="Termino de busqueda"),
    expedienteId: int = Query(..., description="ID del expediente"),
    db: Session = Depends(get_db),
    current_user: ProfesionalSalud = Depends(require_role("ROLE_MEDICO")),
):
    return buscar_por_sse(db, campo, termino, expedienteId)
