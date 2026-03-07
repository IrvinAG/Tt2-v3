from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session

from app.config.database import get_db
from app.config.security import require_role
from app.models.entities import ProfesionalSalud, Consentimiento, Paciente
from app.schemas.schemas import ConsentimientoCreate, ConsentimientoResponse

router = APIRouter(prefix="/api/consentimiento", tags=["Consentimiento"])


@router.post("", response_model=ConsentimientoResponse, status_code=201)
def create_consentimiento(
    data: ConsentimientoCreate,
    db: Session = Depends(get_db),
    current_user: ProfesionalSalud = Depends(require_role("ROLE_MEDICO")),
):
    paciente = db.query(Paciente).filter(Paciente.id == data.pacienteId).first()
    if not paciente:
        raise HTTPException(status_code=404, detail="Paciente no encontrado")

    consent = Consentimiento(
        id_paciente=data.pacienteId,
        tipo_consentimiento=data.tipoConsentimiento,
    )
    db.add(consent)
    db.commit()
    db.refresh(consent)

    return ConsentimientoResponse(
        id=consent.id,
        mensaje="Consentimiento registrado exitosamente",
    )


@router.get("/paciente/{paciente_id}")
def get_consentimientos(
    paciente_id: int,
    db: Session = Depends(get_db),
    current_user: ProfesionalSalud = Depends(require_role("ROLE_MEDICO")),
):
    consents = db.query(Consentimiento).filter(Consentimiento.id_paciente == paciente_id).all()
    return consents
