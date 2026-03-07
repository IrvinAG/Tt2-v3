from fastapi import APIRouter, Depends, HTTPException, Request
from sqlalchemy.orm import Session

from app.config.database import get_db
from app.config.security import verify_password, create_access_token
from app.models.entities import ProfesionalSalud
from app.schemas.schemas import LoginRequest, LoginResponse
from app.middleware.rate_limit import limiter

router = APIRouter(prefix="/api/auth", tags=["Autenticacion"])


@router.post("/login", response_model=LoginResponse)
@limiter.limit("10/minute")
def login(request: Request, data: LoginRequest, db: Session = Depends(get_db)):
    user = db.query(ProfesionalSalud).filter(ProfesionalSalud.username == data.username).first()
    if not user or not verify_password(data.password, user.password_hash):
        raise HTTPException(status_code=401, detail="Credenciales invalidas")

    token = create_access_token({
        "sub": user.username,
        "rol": user.rol,
        "profesionalId": user.id,
    })

    return LoginResponse(
        token=token,
        rol=user.rol,
        nombreCompleto=user.nombre_completo,
        profesionalId=user.id,
    )
