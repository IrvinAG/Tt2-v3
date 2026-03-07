import os
import json

from cryptography.hazmat.primitives.ciphers.aead import AESGCM

IV_LENGTH = 12


def generate_aes_key() -> bytes:
    return AESGCM.generate_key(bit_length=256)


def encrypt(plaintext: str, key: bytes) -> bytes:
    iv = os.urandom(IV_LENGTH)
    aesgcm = AESGCM(key)
    ciphertext = aesgcm.encrypt(iv, plaintext.encode("utf-8"), None)
    return iv + ciphertext


def decrypt(data: bytes, key: bytes) -> str:
    iv = data[:IV_LENGTH]
    ciphertext = data[IV_LENGTH:]
    aesgcm = AESGCM(key)
    plaintext = aesgcm.decrypt(iv, ciphertext, None)
    return plaintext.decode("utf-8")


def encrypt_json(data: dict, key: bytes) -> bytes:
    return encrypt(json.dumps(data, ensure_ascii=False), key)


def decrypt_json(data: bytes, key: bytes) -> dict:
    return json.loads(decrypt(data, key))
