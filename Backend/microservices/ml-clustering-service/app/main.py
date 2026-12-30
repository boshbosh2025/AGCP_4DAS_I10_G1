"""MS4 - ML Clustering Engine (Python / FastAPI / scikit-learn / PostgreSQL).

Lancer :  python -m uvicorn app.main:app --port 8084
"""
import logging
import os
from contextlib import asynccontextmanager
from typing import List
from app.messaging import publish_clustering_completed

from fastapi import FastAPI, HTTPException, status

from app.clustering import ClusteringError, build_groups
from app.database import ClusteringRun, SessionLocal, init_db
from app.schemas import ClusteringRequest, ClusteringResult, HelloResponse, ProposedGroup

# Configuration (modifiable par variables d'environnement, utile pour Docker)
PORT = int(os.getenv("PORT", "8084"))
APP_NAME = "ml-clustering-service"                     # nom dans Eureka
EUREKA_ENABLED = os.getenv("EUREKA_ENABLED", "true").lower() == "true"
EUREKA_SERVER = os.getenv("EUREKA_SERVER", "http://localhost:8761/eureka")
INSTANCE_HOST = os.getenv("INSTANCE_HOST", "localhost")

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s [%(name)s] %(message)s")
log = logging.getLogger("ml")


# Demarrage / arret du service
@asynccontextmanager
async def lifespan(app: FastAPI):
    init_db()                                   # cree la table si elle n'existe pas
    if EUREKA_ENABLED:
        import py_eureka_client.eureka_client as eureka_client
        try:
            await eureka_client.init_async(eureka_server=EUREKA_SERVER, app_name=APP_NAME,
                                           instance_host=INSTANCE_HOST, instance_port=PORT)
            log.info("Enregistre dans Eureka sous le nom %s", APP_NAME)
        except Exception as exc:                # Eureka arrete : le service demarre quand meme
            log.warning("Eureka injoignable (%s)", exc)
    yield
    if EUREKA_ENABLED:
        import py_eureka_client.eureka_client as eureka_client
        try:
            await eureka_client.stop_async()    # se desinscrire proprement d'Eureka
        except Exception:
            pass


app = FastAPI(
    title="ML Clustering Service (MS4)",
    version="1.0.0",
    description="Constitution automatique de groupes d'apprentissage (scikit-learn) avec indicateurs de qualite.",
    docs_url="/swagger-ui",                      # Swagger UI
    openapi_url="/v3/api-docs",                  # meme URL que les services Spring (pour la Gateway)
    servers=[{"url": f"http://localhost:{PORT}", "description": "Direct"},
             {"url": "http://localhost:8080/ml", "description": "Via API Gateway"}],
    lifespan=lifespan,
)


def _to_result(run: ClusteringRun) -> ClusteringResult:
    return ClusteringResult(runId=run.id, strategy=run.strategy, groupSize=run.group_size,
                            algorithm=run.algorithm, globalScore=run.global_score,
                            groups=[ProposedGroup(**g) for g in run.groups], createdAt=run.created_at)


# ---------- Endpoints REST ----------

@app.get("/api/ml/hello", response_model=HelloResponse, tags=["ML Clustering"], summary="Hello MS4")
def hello():
    return HelloResponse(message="hello I'm microservice ML Clustering")


@app.post("/api/ml/clusters", response_model=ClusteringResult, status_code=status.HTTP_201_CREATED,
          tags=["ML Clustering"], summary="Former des groupes a partir des profils des etudiants",
          responses={400: {"description": "Donnees incoherentes (doublon, criteres differents, groupSize trop grand)"},
                     422: {"description": "Validation (groupSize hors 2..10, liste vide...)"}})
@app.post("/api/ml/clusters", response_model=ClusteringResult, status_code=status.HTTP_201_CREATED,
          tags=["ML Clustering"], summary="Former des groupes a partir des profils des etudiants",
          responses={400: {"description": "Donnees incoherentes (doublon, criteres differents, groupSize trop grand)"},
                     422: {"description": "Validation (groupSize hors 2..10, liste vide...)"}})
def create_clusters(request: ClusteringRequest):
    try:
        algorithm, groups, global_score = build_groups(request)       # l'algorithme (clustering.py)
    except ClusteringError as exc:
        raise HTTPException(status_code=400, detail=str(exc))

    with SessionLocal() as db:                                         # enregistrer dans PostgreSQL
        run = ClusteringRun(strategy=request.strategy.value, group_size=request.groupSize,
                            algorithm=algorithm, global_score=global_score,
                            groups=[g.model_dump() for g in groups])
        db.add(run)
        db.commit()
        db.refresh(run)
        log.info("Clustering %s : %d groupes, score global %.3f", run.id, len(groups), global_score)
        result = _to_result(run)

    # Communication asynchrone : annoncer le resultat APRES l'enregistrement
    publish_clustering_completed(result, request.requestId)
    return result


@app.get("/api/ml/runs", response_model=List[ClusteringResult], tags=["ML Clustering"],
         summary="Historique des executions")
def list_runs():
    with SessionLocal() as db:
        return [_to_result(r) for r in db.query(ClusteringRun).order_by(ClusteringRun.id.desc()).all()]


@app.get("/api/ml/runs/{run_id}", response_model=ClusteringResult, tags=["ML Clustering"],
         summary="Lire une execution", responses={404: {"description": "Execution introuvable"}})
def get_run(run_id: int):
    with SessionLocal() as db:
        run = db.get(ClusteringRun, run_id)
        if run is None:
            raise HTTPException(status_code=404, detail=f"Execution {run_id} introuvable")
        return _to_result(run)