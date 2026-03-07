from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session

from app.config.database import get_db
from app.config.security import require_role
from app.models.entities import ProfesionalSalud, Consentimiento, Paciente
from app.schemas.schemas import ConsentimientoCreate, ConsentimientoResponse

router = APIRouter(prefix="/api/consentimiento", tags=["Consentimiento"])


@router.post("", response_model=ConsentimientoResponse)
def create_consentimiento(
    data: ConsentimientoCreate,
    db: Session = Depends(get_db),
    current_user: ProfesionalSalud = Depends(require_role("ROLE_MEDICO")),
):
    paciente = db.query(Paciente).filter(Paciente.id == data.idPaciente).first()
    if not paciente:
        raise HTTPException(status_code=404, detail="Paciente no encontrado")

    consent = Consentimiento(
        id_paciente=data.idPaciente,
        tipo_consentimiento=data.tipoConsentimiento,
    )
    db.add(consent)
    db.commit()
    db.refresh(consent)

    return ConsentimientoResponse(
        id=consent.id,
        idPaciente=consent.id_paciente,
        tipoConsentimiento=consent.tipo_consentimiento,
        fechaHora=consent.fecha_hora,
    )


@router.get("/paciente/{paciente_id}", response_model=list[ConsentimientoResponse])
def get_consentimientos(
    paciente_id: int,
    db: Session = Depends(get_db),
    current_user: ProfesionalSalud = Depends(require_role("ROLE_MEDICO")),
):
    consents = db.query(Consentimiento).filter(Consentimiento.id_paciente == paciente_id).all()
    return [
        ConsentimientoResponse(
            id=c.id,
            idPaciente=c.id_paciente,
            tipoConsentimiento=c.tipo_consentimiento,
            fechaHora=c.fecha_hora,
        )
        for c in consents
    ]
