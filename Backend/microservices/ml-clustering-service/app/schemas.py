"""Schemas Pydantic : ils valident les donnees ET generent la documentation Swagger."""
from datetime import datetime
from enum import Enum
from typing import Dict, List, Optional
from pydantic import BaseModel, Field


class Strategy(str, Enum):
    HETEROGENE = "HETEROGENE"   # groupes varies a l'interieur, comparables entre eux
    HOMOGENE = "HOMOGENE"       # etudiants aux profils proches dans le meme groupe


# ---------- ce que MS4 RECOIT ----------

class StudentProfile(BaseModel):
    studentId: str = Field(..., min_length=1, examples=["S1"])
    # Criteres numeriques du profil (ex : gpa, java, python, communication...)
    features: Dict[str, float] = Field(..., min_length=1,
                                       examples=[{"gpa": 14.5, "java": 8, "communication": 6}])


class ClusteringRequest(BaseModel):
    groupSize: int = Field(..., ge=2, le=10, examples=[3])
    strategy: Strategy = Strategy.HETEROGENE
    students: List[StudentProfile] = Field(..., min_length=2)
    requestId: Optional[str] = None   # id de la demande dans MS3 (renvoye dans l'evenement ClusteringCompleted)

# ---------- ce que MS4 RENVOIE ----------

class GroupQuality(BaseModel):
    diversity: float   # 0..1 : variete des profils dans le groupe
    balance: float     # 0..1 : niveau moyen du groupe proche du niveau moyen de la promotion
    cohesion: float    # 0..1 : profils proches les uns des autres
    score: float       # 0..1 : score global selon la strategie


class ProposedGroup(BaseModel):
    name: str
    members: List[str]
    quality: GroupQuality


class ClusteringResult(BaseModel):
    runId: int
    strategy: Strategy
    groupSize: int
    algorithm: str
    globalScore: float
    groups: List[ProposedGroup]
    createdAt: datetime


class HelloResponse(BaseModel):
    message: str