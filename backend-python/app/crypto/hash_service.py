import hashlib
import hmac
import json


def sha256_hash(data: str) -> str:
    return hashlib.sha256(data.encode("utf-8")).hexdigest()


def sha256_hash_json(data: dict) -> str:
    return sha256_hash(json.dumps(data, sort_keys=True, ensure_ascii=False))


def verify_hash(data: str, expected_hash: str) -> bool:
    return hmac.compare_digest(sha256_hash(data), expected_hash)
