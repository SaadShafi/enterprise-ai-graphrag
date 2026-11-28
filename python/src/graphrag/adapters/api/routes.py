"""GraphRAG endpoints."""

from __future__ import annotations

from functools import lru_cache

from fastapi import APIRouter
from pydantic import BaseModel, ConfigDict, Field

from graphrag.graph.corpus import CORPUS
from graphrag.graph.query import GraphRag, compare
from graphrag.graph.store import Graph


@lru_cache(maxsize=1)
def engine() -> GraphRag:
    return GraphRag(Graph.build(CORPUS), CORPUS)


class AskIn(BaseModel):
    model_config = ConfigDict(extra="forbid")

    question: str = Field(min_length=3, max_length=1_000)


class AskOut(BaseModel):
    strategy: str
    answer: str
    evidence: list[str]


def build_router() -> APIRouter:
    router = APIRouter(prefix="/v1/graph")

    @router.post("/ask", response_model=AskOut)
    def ask(body: AskIn) -> AskOut:
        a = engine().ask(body.question)
        return AskOut(strategy=a.strategy, answer=a.text, evidence=list(a.evidence))

    @router.get("/comparison")
    def comparison() -> dict[str, float]:
        return compare(engine())

    return router
