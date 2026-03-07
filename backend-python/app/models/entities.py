from datetime import datetime, date, timezone

from sqlalchemy import (
    Column, Integer, BigInteger, String, Boolean, Date, DateTime,
    LargeBinary, ForeignKey, Text
)
from sqlalchemy.orm import relationship

from app.config.database import Base


class ProfesionalSalud(Base):
    __tablename__ = "profesional_salud"

    id = Column(BigInteger, primary_key=True, autoincrement=True)
    username = Column(String(50), unique=True, nullable=False)
    password_hash = Column(String(255), nullable=False)
    cedula_profesional = Column(String(20), nullable=False)
    nombre_completo = Column(String(150), nullable=False)
    tipo_personal = Column(String(50), nullable=False)
    rol = Column(String(30), nullable=False)

    registros = relationship("RegistroCripto", back_populates="profesional")


class Paciente(Base):
    __tablename__ = "paciente"

    id = Column(BigInteger, primary_key=True, autoincrement=True)
    curp = Column(String(18), unique=True, nullable=False)
    nombre = Column(String(100), nullable=False)
    apellido_paterno = Column(String(100), nullable=False)
    apellido_materno = Column(String(100))
    fecha_nacimiento = Column(Date, nullable=False)
    sexo = Column(String(20), nullable=False)
    domicilio = Column(String(255))
    telefono = Column(String(15))
    ocupacion = Column(String(100))

    expedientes = relationship("ExpedienteClinico", back_populates="paciente")
    consentimientos = relationship("Consentimiento", back_populates="paciente")


class ExpedienteClinico(Base):
    __tablename__ = "expediente_clinico"

    id = Column(BigInteger, primary_key=True, autoincrement=True)
    id_paciente = Column(BigInteger, ForeignKey("paciente.id"), nullable=False)
    fecha_creacion = Column(DateTime, default=lambda: datetime.now(timezone.utc))
    establecimiento = Column(String(200))

    paciente = relationship("Paciente", back_populates="expedientes")
    notas = relationship("NotaMedica", back_populates="expediente")
    key_store = relationship("KeyStore", back_populates="expediente", uselist=False)


class NotaMedica(Base):
    __tablename__ = "nota_medica"

    id = Column(BigInteger, primary_key=True, autoincrement=True)
    id_expediente = Column(BigInteger, ForeignKey("expediente_clinico.id"), nullable=False)
    tipo_nota = Column(String(255), nullable=False)
    fecha_hora_registro = Column(DateTime, nullable=False, default=lambda: datetime.now(timezone.utc))
    contenido_cifrado = Column(LargeBinary, nullable=False)
    indice_nombre = Column(String(255))
    indice_cie10 = Column(String(255))
    indice_tipo_nota = Column(String(255))
    hash_contenido = Column(String(255), nullable=False)
    tx_blockchain_id = Column(String(255))

    expediente = relationship("ExpedienteClinico", back_populates="notas")
    registros = relationship("RegistroCripto", back_populates="nota")


class KeyStore(Base):
    __tablename__ = "key_store"

    expediente_id = Column(BigInteger, ForeignKey("expediente_clinico.id"), primary_key=True)
    clave_encoded = Column(LargeBinary, nullable=False)
    index_key_encoded = Column(LargeBinary, nullable=False)
    activa = Column(Boolean, default=True)

    expediente = relationship("ExpedienteClinico", back_populates="key_store")


class RegistroCripto(Base):
    __tablename__ = "registro_cripto"

    id = Column(BigInteger, primary_key=True, autoincrement=True)
    id_nota = Column(BigInteger, ForeignKey("nota_medica.id"), nullable=False)
    id_profesional = Column(BigInteger, ForeignKey("profesional_salud.id"), nullable=False)
    hash_nota = Column(String(255), nullable=False)
    fea_firma = Column(String(255))
    tipo_operacion = Column(String(255), nullable=False)
    timestamp = Column(DateTime, nullable=False, default=lambda: datetime.now(timezone.utc))
    tx_blockchain_id = Column(String(255), unique=True)

    nota = relationship("NotaMedica", back_populates="registros")
    profesional = relationship("ProfesionalSalud", back_populates="registros")


class Consentimiento(Base):
    __tablename__ = "consentimiento"

    id = Column(BigInteger, primary_key=True, autoincrement=True)
    id_paciente = Column(BigInteger, ForeignKey("paciente.id"), nullable=False)
    tipo_consentimiento = Column(String(50), nullable=False)
    fecha_hora = Column(DateTime, default=lambda: datetime.now(timezone.utc))

    paciente = relationship("Paciente", back_populates="consentimientos")


class GestionAcceso(Base):
    __tablename__ = "gestion_acceso"

    id = Column(BigInteger, primary_key=True, autoincrement=True)
    id_paciente = Column(BigInteger, ForeignKey("paciente.id"), nullable=False)
    id_profesional = Column(BigInteger, ForeignKey("profesional_salud.id"), nullable=False)
    permiso_asignado = Column(String(50), nullable=False)
