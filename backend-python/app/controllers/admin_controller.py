from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session

from app.config.database import get_db
from app.config.security import require_role, hash_password
from app.models.entities import ProfesionalSalud
from app.schemas.schemas import UsuarioCreate, UsuarioResponse

router = APIRouter(prefix="/api/admin/usuarios", tags=["Administracion"])


@router.post("", response_model=UsuarioResponse)
def create_usuario(
    data: UsuarioCreate,
    db: Session = Depends(get_db),
    current_user: ProfesionalSalud = Depends(require_role("ROLE_ADMIN")),
):
    existing = db.query(ProfesionalSalud).filter(ProfesionalSalud.username == data.username).first()
    if existing:
        raise HTTPException(status_code=409, detail=f"Ya existe un usuario con username '{data.username}'")

    user = ProfesionalSalud(
        username=data.username,
        password_hash=hash_password(data.password),
        cedula_profesional=data.cedulaProfesional,
        nombre_completo=data.nombreCompleto,
        tipo_personal=data.tipoPersonal,
        rol=data.rol,
    )
    db.add(user)
    db.commit()
    db.refresh(user)

    return UsuarioResponse(
        id=user.id,
        username=user.username,
        cedulaProfesional=user.cedula_profesional,
        nombreCompleto=user.nombre_completo,
        tipoPersonal=user.tipo_personal,
        rol=user.rol,
    )


@router.get("", response_model=list[UsuarioResponse])
def list_usuarios(
    db: Session = Depends(get_db),
    current_user: ProfesionalSalud = Depends(require_role("ROLE_ADMIN")),
):
    users = db.query(ProfesionalSalud).all()
    return [
        UsuarioResponse(
            id=u.id,
            username=u.username,
            cedulaProfesional=u.cedula_profesional,
            nombreCompleto=u.nombre_completo,
            tipoPersonal=u.tipo_personal,
            rol=u.rol,
        )
        for u in users
    ]


@router.delete("/{user_id}")
def delete_usuario(
    user_id: int,
    db: Session = Depends(get_db),
    current_user: ProfesionalSalud = Depends(require_role("ROLE_ADMIN")),
):
    user = db.query(ProfesionalSalud).filter(ProfesionalSalud.id == user_id).first()
    if not user:
        raise HTTPException(status_code=404, detail="Usuario no encontrado")
    if user.id == current_user.id:
        raise HTTPException(status_code=400, detail="No puedes eliminar tu propio usuario")
    db.delete(user)
    db.commit()
    return {"mensaje": f"Usuario '{user.username}' eliminado correctamente"}
