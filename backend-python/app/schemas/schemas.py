from datetime import date, datetime
from typing import Optional
from pydantic import BaseModel, Field


class LoginRequest(BaseModel):
    username: str = Field(..., min_length=3, max_length=50)
    password: str = Field(..., min_length=8, max_length=128)


class LoginResponse(BaseModel):
    token: str
    rol: str
    nombreCompleto: str
    profesionalId: int


class PacienteCreate(BaseModel):
    curp: str = Field(..., max_length=18)
    nombre: str = Field(..., max_length=100)
    apellidoPaterno: str = Field(..., max_length=100)
    apellidoMaterno: Optional[str] = Field(None, max_length=100)
    fechaNacimiento: str
    sexo: str = Field(..., max_length=20)
    domicilio: Optional[str] = Field(None, max_length=300)
    telefono: Optional[str] = Field(None, max_length=20)
    ocupacion: Optional[str] = Field(None, max_length=100)
    establecimiento: Optional[str] = Field(None, max_length=200)


class PacienteCreateResponse(BaseModel):
    pacienteId: int
    expedienteId: int
    mensaje: str


class PacienteResponse(BaseModel):
    id: int
    curp: str
    nombre: str
    apellidoPaterno: str
    apellidoMaterno: Optional[str] = None
    fechaNacimiento: date
    sexo: str
    domicilio: Optional[str] = None
    telefono: Optional[str] = None
    ocupacion: Optional[str] = None
    expedienteId: Optional[int] = None

    class Config:
        from_attributes = True


class NotaCreate(BaseModel):
    expedienteId: int
    tipoNota: str = Field(..., max_length=100)
    contenidoClinico: dict
    nombrePaciente: Optional[str] = Field(None, max_length=200)
    cie10Principal: Optional[str] = Field(None, max_length=20)


class NotaResponse(BaseModel):
    id: int
    expedienteId: int
    tipoNota: str
    fechaHoraRegistro: datetime
    contenidoClinico: Optional[dict] = None
    hashContenido: str
    txBlockchainId: Optional[str] = None

    class Config:
        from_attributes = True


class NotaListItem(BaseModel):
    id: int
    tipoNota: str
    fechaHoraRegistro: datetime
    txBlockchainId: Optional[str] = None

    class Config:
        from_attributes = True


class BusquedaRequest(BaseModel):
    campo: str
    termino: str
    expedienteId: int


class ConsentimientoCreate(BaseModel):
    pacienteId: int
    tipoConsentimiento: str = Field(..., max_length=50)


class ConsentimientoResponse(BaseModel):
    id: int
    mensaje: str


class AuditoriaItem(BaseModel):
    txBlockchainId: Optional[str] = None
    timestamp: datetime
    profesionalNombre: str
    profesionalId: Optional[int] = None
    tipoOperacion: str
    idNota: Optional[int] = None
    hashNota: Optional[str] = None


class VerificacionResponse(BaseModel):
    idNota: int
    hashOnChain: Optional[str] = None
    hashRecalculado: Optional[str] = None
    integridadValidada: bool
    mensaje: str


class UsuarioCreate(BaseModel):
    username: str = Field(..., min_length=3, max_length=50)
    password: str = Field(..., min_length=8, max_length=128)
    cedulaProfesional: str = Field(..., max_length=200)
    nombreCompleto: str = Field(..., max_length=200)
    tipoPersonal: str = Field(..., max_length=50)
    rol: str = Field(..., pattern=r"^(ROLE_MEDICO|ROLE_AUDITOR|ROLE_ADMIN)$")


class UsuarioResponse(BaseModel):
    id: int
    username: str
    cedulaProfesional: str
    nombreCompleto: str
    tipoPersonal: str
    rol: str

    class Config:
        from_attributes = True
