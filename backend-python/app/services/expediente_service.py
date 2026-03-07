from datetime import date

from fastapi import HTTPException
from sqlalchemy.orm import Session

from app.models.entities import Paciente, ExpedienteClinico
from app.schemas.schemas import PacienteCreate, PacienteCreateResponse, PacienteResponse
from app.crypto.key_management import create_keys_for_expediente


def crear_paciente_con_expediente(db: Session, data: PacienteCreate) -> PacienteCreateResponse:
    existing = db.query(Paciente).filter(Paciente.curp == data.curp).first()
    if existing:
        raise HTTPException(status_code=400, detail=f"Ya existe un paciente con CURP {data.curp}")

    try:
        fecha = date.fromisoformat(data.fechaNacimiento)
    except ValueError:
        raise HTTPException(status_code=400, detail="Formato de fecha invalido. Use YYYY-MM-DD")

    paciente = Paciente(
        curp=data.curp,
        nombre=data.nombre,
        apellido_paterno=data.apellidoPaterno,
        apellido_materno=data.apellidoMaterno,
        fecha_nacimiento=fecha,
        sexo=data.sexo,
        domicilio=data.domicilio,
        telefono=data.telefono,
        ocupacion=data.ocupacion,
    )
    db.add(paciente)
    db.flush()

    expediente = ExpedienteClinico(
        id_paciente=paciente.id,
        establecimiento=data.establecimiento or "Consultorio de Acupuntura HCE",
    )
    db.add(expediente)
    db.flush()

    create_keys_for_expediente(db, expediente.id)
    db.commit()

    return PacienteCreateResponse(
        pacienteId=paciente.id,
        expedienteId=expediente.id,
        mensaje="Paciente y expediente creados exitosamente",
    )


def listar_pacientes(db: Session) -> list:
    pacientes = db.query(Paciente).all()
    result = []
    for p in pacientes:
        exp = db.query(ExpedienteClinico).filter(ExpedienteClinico.id_paciente == p.id).first()
        result.append(PacienteResponse(
            id=p.id,
            curp=p.curp,
            nombre=p.nombre,
            apellidoPaterno=p.apellido_paterno,
            apellidoMaterno=p.apellido_materno,
            fechaNacimiento=p.fecha_nacimiento,
            sexo=p.sexo,
            domicilio=p.domicilio,
            telefono=p.telefono,
            ocupacion=p.ocupacion,
            expedienteId=exp.id if exp else None,
        ))
    return result


def obtener_paciente(db: Session, paciente_id: int) -> PacienteResponse:
    p = db.query(Paciente).filter(Paciente.id == paciente_id).first()
    if not p:
        raise HTTPException(status_code=404, detail="Paciente no encontrado")
    exp = db.query(ExpedienteClinico).filter(ExpedienteClinico.id_paciente == p.id).first()
    return PacienteResponse(
        id=p.id,
        curp=p.curp,
        nombre=p.nombre,
        apellidoPaterno=p.apellido_paterno,
        apellidoMaterno=p.apellido_materno,
        fechaNacimiento=p.fecha_nacimiento,
        sexo=p.sexo,
        domicilio=p.domicilio,
        telefono=p.telefono,
        ocupacion=p.ocupacion,
        expedienteId=exp.id if exp else None,
    )
