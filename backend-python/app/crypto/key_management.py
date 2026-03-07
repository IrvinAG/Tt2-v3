from sqlalchemy.orm import Session

from app.models.entities import KeyStore
from app.crypto.aes_gcm import generate_aes_key
from app.crypto.sse_index import generate_index_key


def create_keys_for_expediente(db: Session, expediente_id: int) -> KeyStore:
    ks = KeyStore(
        expediente_id=expediente_id,
        clave_encoded=generate_aes_key(),
        index_key_encoded=generate_index_key(),
        activa=True,
    )
    db.add(ks)
    db.flush()
    return ks


def get_active_key(db: Session, expediente_id: int) -> KeyStore | None:
    return db.query(KeyStore).filter(
        KeyStore.expediente_id == expediente_id,
        KeyStore.activa == True
    ).first()


def shred_key(db: Session, expediente_id: int) -> bool:
    ks = db.query(KeyStore).filter(KeyStore.expediente_id == expediente_id).first()
    if ks is None:
        return False
    ks.activa = False
    ks.clave_encoded = b'\x00' * 32
    ks.index_key_encoded = b'\x00' * 32
    db.flush()
    return True
