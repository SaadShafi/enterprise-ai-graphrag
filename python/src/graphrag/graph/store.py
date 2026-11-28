"""Property graph, pattern-based extraction, communities and multi-hop search."""

from __future__ import annotations

import re
from collections import Counter, deque
from dataclasses import dataclass, field
from typing import Protocol

NAME = r"([A-Z][A-Za-z0-9]+(?:\s+[A-Z][A-Za-z0-9]+)*)"
PATTERNS: tuple[tuple[str, re.Pattern[str], str, str], ...] = (
    ("CEO_OF", re.compile(rf"{NAME} is the CEO of {NAME}"), "Person", "Organization"),
    ("ACQUIRED", re.compile(rf"{NAME} acquired {NAME}"), "Organization", "Organization"),
    ("OWNS", re.compile(rf"{NAME} owns {NAME}"), "Organization", "Organization"),
    (
        "SUBSIDIARY_OF",
        re.compile(rf"{NAME} is a subsidiary of {NAME}"),
        "Organization",
        "Organization",
    ),
    (
        "HEADQUARTERED_IN",
        re.compile(rf"{NAME} is headquartered in {NAME}"),
        "Organization",
        "Place",
    ),
    ("SUPPLIES", re.compile(rf"{NAME} supplies {NAME}"), "Organization", "Organization"),
    (
        "PARTNERED_WITH",
        re.compile(rf"{NAME} partnered with {NAME}"),
        "Organization",
        "Organization",
    ),
    ("INVESTED_IN", re.compile(rf"{NAME} invested in {NAME}"), "Organization", "Organization"),
)
VERB = {
    "CEO_OF": "is the CEO of",
    "ACQUIRED": "acquired",
    "OWNS": "owns",
    "SUBSIDIARY_OF": "is a subsidiary of",
    "HEADQUARTERED_IN": "is headquartered in",
    "SUPPLIES": "supplies",
    "PARTNERED_WITH": "partnered with",
    "INVESTED_IN": "invested in",
}


@dataclass(frozen=True)
class Edge:
    source: str
    relation: str
    target: str
    evidence: str

    def sentence(self) -> str:
        return f"{self.source} {VERB.get(self.relation, self.relation.lower())} {self.target}"


class ExtractorPort(Protocol):
    def extract(self, sentence: str) -> list[tuple[str, str, str, str, str]]: ...


class PatternExtractor:
    """Returns (source, source_type, relation, target, target_type) tuples."""

    def extract(self, sentence: str) -> list[tuple[str, str, str, str, str]]:
        out = []
        for relation, pattern, s_type, t_type in PATTERNS:
            for m in pattern.finditer(sentence):
                out.append((m.group(1), s_type, relation, m.group(2), t_type))
        return out


@dataclass
class Graph:
    nodes: dict[str, str] = field(default_factory=dict)
    edges: list[Edge] = field(default_factory=list)

    @classmethod
    def build(cls, sentences: list[str], extractor: ExtractorPort | None = None) -> Graph:
        graph, ex = cls(), extractor or PatternExtractor()
        for sentence in sentences:
            for src, s_type, rel, tgt, t_type in ex.extract(sentence):
                graph.nodes.setdefault(src, s_type)
                graph.nodes.setdefault(tgt, t_type)
                graph.edges.append(Edge(src, rel, tgt, sentence))
        return graph

    def neighbours(self, node: str) -> list[Edge]:
        return [e for e in self.edges if node in (e.source, e.target)]

    def shortest_path(self, start: str, goal: str, max_hops: int = 5) -> list[Edge] | None:
        if start not in self.nodes or goal not in self.nodes:
            return None
        queue: deque[tuple[str, list[Edge]]] = deque([(start, [])])
        seen = {start}
        while queue:
            node, path = queue.popleft()
            if node == goal:
                return path
            if len(path) >= max_hops:
                continue
            for edge in self.neighbours(node):
                nxt = edge.target if edge.source == node else edge.source
                if nxt not in seen:
                    seen.add(nxt)
                    queue.append((nxt, [*path, edge]))
        return None

    def communities(self) -> dict[str, list[str]]:
        """Greedy modularity maximisation (Clauset-Newman-Moore style agglomeration)."""
        m = len(self.edges)
        if m == 0:
            return {n: [n] for n in self.nodes}
        community = {n: n for n in self.nodes}
        degree = Counter[str]()
        for e in self.edges:
            degree[e.source] += 1
            degree[e.target] += 1
        while True:
            between: Counter[tuple[str, str]] = Counter()
            for e in self.edges:
                a, b = community[e.source], community[e.target]
                if a != b:
                    between[(min(a, b), max(a, b))] += 1
            totals: Counter[str] = Counter()
            for node, c in community.items():
                totals[c] += degree[node]
            best, best_gain = None, 0.0
            for (a, b), count in sorted(between.items()):
                gain = 2 * (count / (2 * m) - (totals[a] / (2 * m)) * (totals[b] / (2 * m)))
                if gain > best_gain + 1e-12:
                    best, best_gain = (a, b), gain
            if best is None:
                break
            keep, drop = best
            for node, c in community.items():
                if c == drop:
                    community[node] = keep
        groups: dict[str, list[str]] = {}
        for node, label in community.items():
            groups.setdefault(label, []).append(node)
        return {k: sorted(v) for k, v in groups.items()}

    def mentioned(self, text: str) -> list[str]:
        lowered = text.lower()
        found = [n for n in self.nodes if n.lower() in lowered]
        # prefer the longest names (e.g. "Indus Digital Bank" over "Indus")
        return sorted(found, key=lambda n: (lowered.index(n.lower()), -len(n)))
