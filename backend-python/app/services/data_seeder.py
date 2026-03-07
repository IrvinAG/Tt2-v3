import logging

from sqlalchemy.orm import Session

from app.models.entities import ProfesionalSalud
from app.config.security import hash_password

logger = logging.getLogger(__name__)

SEED_USERS = [
    {
        "username": "medico",
        "password": "Med1c0_Hce#2024",
        "cedula_profesional": "CED-MED-001",
        "nombre_completo": "Dr. Juan Perez Garcia",
        "tipo_personal": "Medico Acupunturista",
        "rol": "ROLE_MEDICO",
    },
    {
        "username": "auditor",
        "password": "Aud1t0r_Hce#2024",
        "cedula_profesional": "CED-AUD-001",
        "nombre_completo": "Lic. Maria Lopez Hernandez",
        "tipo_personal": "Auditor Clinico",
        "rol": "ROLE_AUDITOR",
    },
    {
        "username": "admin",
        "password": "Adm1n_Hce#2024",
        "cedula_profesional": "CED-ADM-001",
        "nombre_completo": "Ing. Carlos Martinez Ruiz",
        "tipo_personal": "Administrador de Sistemas",
        "rol": "ROLE_ADMIN",
    },
]


def seed_users(db: Session):
    for user_data in SEED_USERS:
        existing = db.query(ProfesionalSalud).filter(
            ProfesionalSalud.username == user_data["username"]
        ).first()
        if existing:
            continue

        user = ProfesionalSalud(
            username=user_data["username"],
            password_hash=hash_password(user_data["password"]),
            cedula_profesional=user_data["cedula_profesional"],
            nombre_completo=user_data["nombre_completo"],
            tipo_personal=user_data["tipo_personal"],
            rol=user_data["rol"],
        )
        db.add(user)
        logger.info(f"Seeded user: {user_data['username']} ({user_data['rol']})")

    db.commit()
    logger.info("Data seeding complete")
