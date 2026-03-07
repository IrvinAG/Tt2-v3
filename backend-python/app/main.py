import logging

from fastapi import FastAPI, Request
from fastapi.exceptions import RequestValidationError
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from starlette.exceptions import HTTPException as StarletteHTTPException
from slowapi import _rate_limit_exceeded_handler
from slowapi.errors import RateLimitExceeded

from app.config.settings import get_settings
from app.config.database import engine, SessionLocal, Base
from app.middleware.security_headers import SecurityHeadersMiddleware
from app.middleware.rate_limit import limiter
from app.services.data_seeder import seed_users

from app.controllers import (
    auth_controller,
    paciente_controller,
    nota_controller,
    busqueda_controller,
    consentimiento_controller,
    auditoria_controller,
    arco_controller,
    admin_controller,
    sse_controller,
)

logging.basicConfig(level=logging.INFO, format="%(asctime)s [%(levelname)s] %(name)s: %(message)s")
logger = logging.getLogger(__name__)

settings = get_settings()

app = FastAPI(
    title="HCE Blockchain - Backend Python",
    description="Historia Clinica Electronica con cifrado AES-256-GCM, SSE, y Blockchain",
    version="3.0.0",
)

app.state.limiter = limiter
app.add_exception_handler(RateLimitExceeded, _rate_limit_exceeded_handler)

app.add_middleware(SecurityHeadersMiddleware)
app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.cors_origins_list,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

@app.exception_handler(StarletteHTTPException)
async def http_exception_handler(request: Request, exc: StarletteHTTPException):
    return JSONResponse(status_code=exc.status_code, content={"error": str(exc.detail)})


@app.exception_handler(RequestValidationError)
async def validation_exception_handler(request: Request, exc: RequestValidationError):
    errors = "; ".join([f"{e['loc'][-1]}: {e['msg']}" for e in exc.errors()])
    return JSONResponse(status_code=400, content={"error": errors})


app.include_router(auth_controller.router)
app.include_router(paciente_controller.router)
app.include_router(nota_controller.router)
app.include_router(busqueda_controller.router)
app.include_router(consentimiento_controller.router)
app.include_router(auditoria_controller.router)
app.include_router(arco_controller.router)
app.include_router(admin_controller.router)
app.include_router(sse_controller.router)


@app.on_event("startup")
def on_startup():
    logger.info("Creating database tables...")
    Base.metadata.create_all(bind=engine)
    logger.info("Tables created successfully")

    logger.info("Seeding initial data...")
    db = SessionLocal()
    try:
        seed_users(db)
    finally:
        db.close()

    logger.info(f"HCE Backend Python running on port {settings.SERVER_PORT}")
    logger.info(f"CORS origins: {settings.cors_origins_list}")
    logger.info(f"Fabric enabled: {settings.FABRIC_ENABLED}")


@app.get("/api/health")
def health_check():
    return {"status": "UP", "version": "3.0.0-python"}
