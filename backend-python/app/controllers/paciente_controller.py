from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session

from app.config.database import get_db
from app.config.security import require_role
from app.models.entities import ProfesionalSalud
from app.schemas.schemas import PacienteCreate, PacienteCreateResponse, PacienteResponse
from app.services.expediente_service import crear_paciente_con_expediente, listar_pacientes, obtener_paciente

router = APIRouter(prefix="/api/pacientes", tags=["Pacientes"])


@router.post("", response_model=PacienteCreateResponse, status_code=201)
def create_paciente(
    data: PacienteCreate,
    db: Session = Depends(get_db),
    current_user: ProfesionalSalud = Depends(require_role("ROLE_MEDICO")),
):
    return crear_paciente_con_expediente(db, data)


@router.get("", response_model=list[PacienteResponse])
def list_pacientes(
    db: Session = Depends(get_db),
    current_user: ProfesionalSalud = Depends(require_role("ROLE_MEDICO")),
):
    return listar_pacientes(db)


@router.get("/{paciente_id}", response_model=PacienteResponse)
def get_paciente(
    paciente_id: int,
    db: Session = Depends(get_db),
    current_user: ProfesionalSalud = Depends(require_role("ROLE_MEDICO")),
):
    return obtener_paciente(db, paciente_id)
