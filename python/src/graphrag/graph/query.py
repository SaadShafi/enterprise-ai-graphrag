"""Query routing: multi-hop paths, local neighbourhoods, global summaries, plain retrieval."""

from __future__ import annotations

import math
import re
from collections import Counter
from dataclasses import dataclass

from graphrag.graph.store import Edge, Graph

GLOBAL_CUES = ("overview", "main themes", "summar", "landscape", "ecosystem")
STOP = frozenset(
    [
        "a",
        "an",
        "the",
        "is",
        "was",
        "of",
        "in",
        "on",
        "for",
        "to",
        "and",
        "by",
        "what",
        "who",
        "which",
        "how",
        "with",
        "are",
        "does",
        "do",
    ]
)


@dataclass(frozen=True)
class GraphAnswer:
    strategy: str
    text: str
    evidence: tuple[str, ...]


def _tok(text: str) -> list[str]:
    return [t for t in re.findall(r"[a-z0-9]+", text.lower()) if t not in STOP]


class PlainRag:
    """BM25 over sentences: the baseline GraphRAG is compared with."""

    def __init__(self, sentences: list[str]) -> None:
        self.sentences = sentences
        self.tokens = [_tok(s) for s in sentences]
        df = Counter(t for toks in self.tokens for t in set(toks))
        self.idf = {t: math.log(1 + (len(sentences) - f + 0.5) / (f + 0.5)) for t, f in df.items()}

    def top(self, question: str, k: int = 2) -> list[str]:
        q = _tok(question)
        scored = sorted(
            (
                (sum(self.idf.get(t, 0) for t in q if t in toks), s)
                for s, toks in zip(self.sentences, self.tokens, strict=True)
            ),
            key=lambda x: -x[0],
        )
        return [s for score, s in scored[:k] if score > 0]


class GraphRag:
    def __init__(self, graph: Graph, sentences: list[str]) -> None:
        self.graph = graph
        self.plain = PlainRag(sentences)

    def ask(self, question: str) -> GraphAnswer:
        lowered = question.lower()
        if any(cue in lowered for cue in GLOBAL_CUES):
            return self._global()
        entities: list[str] = []
        for e in self.graph.mentioned(question):
            if not any(e in other and e != other for other in entities):
                entities.append(e)
        entities = [e for e in entities if not any(e != o and e in o for o in entities)]
        if len(entities) >= 2:
            path = self.graph.shortest_path(entities[0], entities[1])
            if path:
                return self._path_answer(path)
        if len(entities) == 1:
            return self._local(entities[0], question)
        evidence = tuple(self.plain.top(question))
        return GraphAnswer("plain_rag", " ".join(evidence) or "I don't know.", evidence)

    def _path_answer(self, path: list[Edge]) -> GraphAnswer:
        chain = "; ".join(e.sentence() for e in path)
        return GraphAnswer(
            "multi_hop", f"{len(path)}-hop connection: {chain}.", tuple(e.evidence for e in path)
        )

    def _local(self, entity: str, question: str) -> GraphAnswer:
        q = set(_tok(question))
        edges = self.graph.neighbours(entity)
        ranked = sorted(edges, key=lambda e: -len(q & set(_tok(e.sentence()))))
        chosen = ranked[:3]
        return GraphAnswer(
            "local",
            "; ".join(e.sentence() for e in chosen) + ".",
            tuple(e.evidence for e in chosen),
        )

    def _global(self) -> GraphAnswer:
        groups = sorted(self.graph.communities().values(), key=len, reverse=True)
        parts = []
        for members in groups[:3]:
            hubs = sorted(members, key=lambda n: -len(self.graph.neighbours(n)))[:3]
            parts.append("cluster around " + ", ".join(hubs))
        return GraphAnswer("global", "Main groups: " + "; ".join(parts) + ".", ())


MULTI_HOP_GOLDEN: list[tuple[str, list[str]]] = [
    ("How is Ayesha Rahman connected to QuickPay Wallet?", ["acquired", "owns"]),
    ("What links Sana Malik to Indus Digital Bank?", ["CEO of Cloudnine", "supplies"]),
    ("How is Indus Digital Bank related to National Payments Corporation?", ["Raast Connect"]),
    ("How is Green Valley Ventures connected to Kisan Cooperative?", ["AgriPay"]),
]


def compare(engine: GraphRag) -> dict[str, float]:
    graph_ok = plain_ok = 0
    for question, must_contain in MULTI_HOP_GOLDEN:
        graph_text = engine.ask(question).text
        plain_text = " ".join(engine.plain.top(question))
        graph_ok += all(m.lower() in graph_text.lower() for m in must_contain)
        plain_ok += all(m.lower() in plain_text.lower() for m in must_contain)
    n = len(MULTI_HOP_GOLDEN)
    return {"questions": n, "graph_rag_accuracy": graph_ok / n, "plain_rag_accuracy": plain_ok / n}
