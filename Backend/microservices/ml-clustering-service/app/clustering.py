"""Algorithme de constitution des groupes (scikit-learn)."""
import math
from typing import List, Tuple

import numpy as np
from sklearn.cluster import KMeans
from sklearn.preprocessing import MinMaxScaler

from app.schemas import ClusteringRequest, GroupQuality, ProposedGroup, Strategy


class ClusteringError(ValueError):
    """Donnees impossibles a traiter (-> 400)."""


# ---------- 1. Preparer les donnees ----------

def _build_matrix(request: ClusteringRequest) -> Tuple[List[str], np.ndarray]:
    ids = [s.studentId for s in request.students]
    if len(set(ids)) != len(ids):
        raise ClusteringError("Un studentId apparait plusieurs fois")

    # Tous les etudiants doivent avoir les memes criteres
    keys = sorted(request.students[0].features.keys())
    for s in request.students:
        if sorted(s.features.keys()) != keys:
            raise ClusteringError(f"L'etudiant {s.studentId} n'a pas les memes criteres que les autres ({keys})")

    # Une ligne par etudiant, une colonne par critere
    raw = np.array([[s.features[k] for k in keys] for s in request.students], dtype=float)
    # Normalisation entre 0 et 1 : chaque critere a le meme poids (gpa sur 20, java sur 10...)
    matrix = MinMaxScaler().fit_transform(raw)
    return ids, matrix


# ---------- 2. Former les groupes ----------

def _heterogeneous(matrix: np.ndarray, n_groups: int) -> List[List[int]]:
    """HETEROGENE : repartition "serpentin".
    On trie les etudiants par niveau global, puis on distribue 1,2,3 puis 3,2,1...
    Chaque groupe recoit des forts, des moyens et des plus faibles -> groupes equilibres."""
    scores = matrix.mean(axis=1)                 # niveau global de chaque etudiant
    order = list(np.argsort(-scores))            # du plus fort au plus faible
    groups: List[List[int]] = [[] for _ in range(n_groups)]
    forward = True
    for start in range(0, len(order), n_groups):
        chunk = order[start:start + n_groups]
        targets = range(n_groups) if forward else reversed(range(n_groups))
        for idx, g in zip(chunk, targets):
            groups[g].append(int(idx))
        forward = not forward                    # on change de sens a chaque tour
    return [g for g in groups if g]


def _homogeneous(matrix: np.ndarray, n_groups: int, capacity: int) -> List[List[int]]:
    """HOMOGENE : K-Means (machine learning) puis affectation avec capacite.
    Chaque etudiant va vers le centre le plus proche qui a encore de la place
    -> profils proches dans le meme groupe, et tailles respectees."""
    km = KMeans(n_clusters=n_groups, n_init=10, random_state=42).fit(matrix)
    dist = km.transform(matrix)                  # distance de chaque etudiant a chaque centre
    pairs = sorted((dist[i, c], i, c) for i in range(len(matrix)) for c in range(n_groups))
    groups: List[List[int]] = [[] for _ in range(n_groups)]
    placed = set()
    for _, i, c in pairs:                        # du plus proche au plus lointain
        if i not in placed and len(groups[c]) < capacity:
            groups[c].append(i)
            placed.add(i)
    return [g for g in groups if g]


# ---------- 3. Mesurer la qualite d'un groupe ----------

def _quality(members: List[int], matrix: np.ndarray, strategy: Strategy) -> GroupQuality:
    sub = matrix[members]
    max_dist = math.sqrt(matrix.shape[1]) or 1.0
    if len(sub) > 1:
        # distance moyenne entre les membres (0 = identiques, 1 = tres differents)
        dists = [np.linalg.norm(sub[a] - sub[b]) for a in range(len(sub)) for b in range(a + 1, len(sub))]
        diversity = float(np.mean(dists) / max_dist)
    else:
        diversity = 0.0
    cohesion = 1.0 - diversity
    # equilibre : niveau du groupe proche du niveau moyen de toute la promotion
    balance = 1.0 - abs(float(sub.mean()) - float(matrix.mean()))
    main = diversity if strategy == Strategy.HETEROGENE else cohesion
    score = 0.5 * main + 0.5 * balance

    def r(x: float) -> float:
        return round(max(0.0, min(1.0, x)), 3)

    return GroupQuality(diversity=r(diversity), balance=r(balance), cohesion=r(cohesion), score=r(score))


# ---------- Fonction principale (appelee par main.py) ----------

def build_groups(request: ClusteringRequest) -> Tuple[str, List[ProposedGroup], float]:
    ids, matrix = _build_matrix(request)
    n = len(ids)
    if request.groupSize > n:
        raise ClusteringError(f"groupSize ({request.groupSize}) est plus grand que le nombre d'etudiants ({n})")

    n_groups = math.ceil(n / request.groupSize)  # ex : 9 etudiants, groupes de 3 -> 3 groupes
    if request.strategy == Strategy.HETEROGENE:
        algorithm = "Repartition serpentin sur le niveau global (MinMaxScaler)"
        index_groups = _heterogeneous(matrix, n_groups)
    else:
        algorithm = "K-Means (scikit-learn) avec affectation sous contrainte de taille"
        index_groups = _homogeneous(matrix, n_groups, capacity=request.groupSize)

    groups = [
        ProposedGroup(name=f"Groupe {k + 1}",
                      members=[ids[i] for i in members],
                      quality=_quality(members, matrix, request.strategy))
        for k, members in enumerate(index_groups)
    ]
    global_score = round(float(np.mean([g.quality.score for g in groups])), 3)
    return algorithm, groups, global_score