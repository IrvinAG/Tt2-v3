from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session

from app.config.database import get_db
from app.config.security import require_role
from app.models.entities import ProfesionalSalud
from app.schemas.schemas import NotaCreate, NotaResponse, NotaListItem
from app.services.nota_service import crear_nota, consultar_nota, listar_notas_expediente

router = APIRouter(prefix="/api/notas", tags=["Notas Medicas"])


@router.post("", response_model=NotaResponse)
def create_nota(
    data: NotaCreate,
    db: Session = Depends(get_db),
    current_user: ProfesionalSalud = Depends(require_role("ROLE_MEDICO")),
):
    return crear_nota(db, data, current_user.id)


@router.get("/{nota_id}", response_model=NotaResponse)
def get_nota(
    nota_id: int,
    db: Session = Depends(get_db),
    current_user: ProfesionalSalud = Depends(require_role("ROLE_MEDICO")),
):
    return consultar_nota(db, nota_id, current_user.id)


@router.get("/expediente/{expediente_id}", response_model=list[NotaListItem])
def list_notas(
    expediente_id: int,
    db: Session = Depends(get_db),
    current_user: ProfesionalSalud = Depends(require_role("ROLE_MEDICO")),
):
    return listar_notas_expediente(db, expediente_id)
