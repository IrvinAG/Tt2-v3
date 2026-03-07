from pathlib import Path
from urllib.parse import quote_plus

from pydantic_settings import BaseSettings
from functools import lru_cache

PROJECT_ROOT = Path(__file__).resolve().parent.parent.parent.parent


class Settings(BaseSettings):
    DB_HOST: str = "localhost"
    DB_PORT: int = 5432
    DB_NAME: str = "hce_db"
    DB_USER: str = "hce_user"
    DB_PASSWORD: str = "HceD3v_P@ss2024"

    JWT_SECRET: str = "PJOgSIktAhqcENEGE+XdhFeXdk5UZRp7a6YJQj2VDfsJnFdXwTp5sw4CX6KbztC3E5+SF5vQ6puz2X86Y9m2TA=="
    JWT_EXPIRATION: int = 3600000
    JWT_ALGORITHM: str = "HS256"

    SERVER_PORT: int = 8080
    CORS_ALLOWED_ORIGINS: str = "http://localhost:5173,http://localhost:5174"

    FABRIC_ENABLED: bool = False

    @property
    def DATABASE_URL(self) -> str:
        return f"postgresql://{self.DB_USER}:{quote_plus(self.DB_PASSWORD)}@{self.DB_HOST}:{self.DB_PORT}/{self.DB_NAME}"

    @property
    def cors_origins_list(self) -> list[str]:
        return [o.strip() for o in self.CORS_ALLOWED_ORIGINS.split(",")]

    class Config:
        env_file = str(PROJECT_ROOT / ".env")
        env_file_encoding = "utf-8"


@lru_cache
def get_settings() -> Settings:
    return Settings()
