# ADR 0001: Java for the enterprise service, Python for models

**Status:** Accepted

## Context

GraphRAG Knowledge Assistant needs both state-of-the-art ML tooling and enterprise-grade integration,
security and operability.

## Decision

Python owns training, evaluation and inference (LLM entity and relation extraction, Graph building, community summaries, evaluation vs plain RAG).
Java owns the public API, security, workflows and integration (LangChain4j service querying Neo4j (Cypher + vector search), Entity APIs).
They communicate over a versioned HTTP contract (`POST /v1/predict`) and, where
streaming is needed, Kafka events with a schema registry. Lead language for this project:
**Both**.

## Consequences

- Each side uses its strongest ecosystem; no logic is written twice.
- The contract must be versioned and tested on both sides.
- Two build toolchains in CI (Gradle and uv).
