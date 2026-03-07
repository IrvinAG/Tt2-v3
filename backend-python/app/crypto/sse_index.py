import hmac
import hashlib


def generate_index_key() -> bytes:
    import os
    return os.urandom(32)


def compute_blind_index(field: str, value: str, key: bytes) -> str:
    message = f"{field}:{value.lower().strip()}".encode("utf-8")
    return hmac.new(key, message, hashlib.sha256).hexdigest()
