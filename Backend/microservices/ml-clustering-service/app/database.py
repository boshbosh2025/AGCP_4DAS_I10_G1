"""Base PostgreSQL : historique des executions de clustering (une base propre a MS4)."""
import os
from datetime import datetime, timezone

from sqlalchemy import JSON, Column, DateTime, Float, Integer, String, create_engine
from sqlalchemy.orm import declarative_base, sessionmaker

# Adresse de la base (modifiable par variable d'environnement, utile pour Docker)
DATABASE_URL = os.getenv("DATABASE_URL", "postgresql+psycopg2://ml:ml@localhost:5432/ml_clustering_db")

engine = create_engine(DATABASE_URL, pool_pre_ping=True)       # la connexion a PostgreSQL
SessionLocal = sessionmaker(bind=engine, autoflush=False)      # pour ouvrir une session (une "transaction")
Base = declarative_base()


# La table "clustering_runs" : une ligne par execution du clustering
class ClusteringRun(Base):
    __tablename__ = "clustering_runs"

    id = Column(Integer, primary_key=True, autoincrement=True)
    strategy = Column(String(20), nullable=False)
    group_size = Column(Integer, nullable=False)
    algorithm = Column(String(200), nullable=False)
    global_score = Column(Float, nullable=False)
    groups = Column(JSON, nullable=False)          # resultat complet (groupes + qualite)
    created_at = Column(DateTime(timezone=True), default=lambda: datetime.now(timezone.utc))


def init_db() -> None:
    # Cree la table au demarrage si elle n'existe pas (comme ddl-auto=update)
    Base.metadata.create_all(bind=engine)