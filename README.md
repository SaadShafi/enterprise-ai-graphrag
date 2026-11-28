# GraphRAG Knowledge Assistant

[![Java CI](https://github.com/SaadShafi/enterprise-ai-graphrag/actions/workflows/java-ci.yml/badge.svg)](https://github.com/SaadShafi/enterprise-ai-graphrag/actions/workflows/java-ci.yml) [![Python CI](https://github.com/SaadShafi/enterprise-ai-graphrag/actions/workflows/python-ci.yml/badge.svg)](https://github.com/SaadShafi/enterprise-ai-graphrag/actions/workflows/python-ci.yml) [![CodeQL](https://github.com/SaadShafi/enterprise-ai-graphrag/actions/workflows/codeql.yml/badge.svg)](https://github.com/SaadShafi/enterprise-ai-graphrag/actions/workflows/codeql.yml) ![License](https://img.shields.io/badge/license-Apache--2.0-blue) ![Java](https://img.shields.io/badge/Java-21-orange) ![Python](https://img.shields.io/badge/Python-3.12-blue)

> **Project 14 of 16** in [**Enterprise AI Lab**](https://github.com/SaadShafi/enterprise-ai-lab): open-source, production-grade AI in Java + Python.
> Category: **RAG** - Lead language: **Both**

Knowledge-graph-augmented retrieval for multi-hop questions, compared against plain RAG.

## What's implemented

### Python GraphRAG engine (`graph/`)
- **Knowledge-graph extraction**: entity and relation extraction from text with precise patterns (CEO of, acquired, owns, subsidiary of, headquartered in, supplies, partnered with, invested in). An `ExtractorPort` lets an LLM extractor take over for open-domain text. Every edge keeps the **source sentence as evidence**
- **Property graph store** with typed nodes, relation types and evidence
- **Community detection** (label propagation) with an extractive **community summary** for "global" questions
- **Query router**:
  - **Two entities**: shortest-path multi-hop reasoning (BFS) with an evidence chain
  - **One entity**: local neighbourhood search
  - **Overview questions**: global community summaries
  - **Otherwise**: falls back to plain retrieval
- **Comparison with plain RAG**: a BM25 sentence retriever answers the same multi-hop golden set, and the report shows where graph traversal wins

### Java graph layer
- **Injection-safe Cypher builder**: values are always bound parameters, while labels and relationship types are checked against an allow-list. String concatenation of user input is never used
- **Graph port** with an in-memory adapter for tests and local runs, and the same queries for Neo4j
- **Path endpoint** for multi-hop questions

## API

| Method | Path | Service | Purpose |
| --- | --- | --- | --- |
| POST | `/v1/graph/ask` | Python | Route and answer a question with graph evidence |
| GET | `/v1/graph/comparison` | Python | GraphRAG vs plain RAG on the multi-hop golden set |
| GET | `/api/v1/graph/path?from=&to=` | Java | Shortest relationship path between two entities |


## Architecture

```mermaid
flowchart LR
    client["Client / upstream system"] -->|HTTPS + OAuth2 JWT| api
    subgraph java["Java 21 - Spring Boot (hexagonal)"]
        api["REST adapter<br/>/api/v1/questions"] --> uc["Use case<br/>GraphService"]
        uc --> policy["RiskPolicy<br/>(domain)"]
        uc --> audit["Audit adapter<br/>(masked)"]
        uc --> mlc["ML client adapter<br/>circuit breaker"]
    end
    subgraph py["Python 3.12 - FastAPI (clean architecture)"]
        ep["/v1/predict<br/>service token"] --> svc["PredictionService"] --> strat["ModelStrategy<br/>baseline, then trained model"]
    end
    mlc -->|REST, X-Service-Token| ep
```

| | Java (enterprise) | Python (AI) |
| --- | --- | --- |
| Role | LangChain4j service querying Neo4j (Cypher + vector search)<br/>Entity APIs | LLM entity and relation extraction<br/>Graph building, community summaries, evaluation vs plain RAG |
| Framework | Spring Boot 3, Java 21 | FastAPI, Python 3.12 |
| Architecture | Hexagonal (ports and adapters), enforced by ArchUnit | Clean architecture |

**Target stack:** Neo4j (graph + vector index), LangChain4j, LangGraph, Microsoft GraphRAG / custom pipeline

**Design patterns:** Strategy (local vs global search), Builder (Cypher queries), Repository, Composite

**System design:** Graph built offline; a query router picks graph traversal, vector search or both.

**Big data:** Optional: Spark for entity extraction over a large corpus.

## Quick start

```bash
git clone https://github.com/SaadShafi/enterprise-ai-graphrag.git && cd enterprise-ai-graphrag

# Python model service
cd python && uv sync && uv run pytest
ML_ENVIRONMENT=dev uv run uvicorn graphrag.main:app --reload   # http://localhost:8000/docs

# Java enterprise service (new terminal)
cd java && ./gradlew test bootRun                                  # http://localhost:8080

# Or the whole stack
cp .env.example .env && docker compose up --build
```

## Security

Security is a prerequisite here, not an afterthought:

- OAuth2/OIDC JWT with the `ai.analyze` scope, deny-by-default authorisation
- Validation at every boundary, request size limits, no internal errors leaked
- Service-to-service token (constant-time check); the service refuses to start without secrets outside dev
- Fail-safe circuit breaker: a model outage routes cases to manual review, never auto-approves
- Masked identifiers in the audit trail; non-root, minimal container images
- CodeQL, Dependabot, dependency review and pip-audit on every change

Project focus: Cypher-injection prevention (parameterised queries only); Node-level permissions.
See the [threat model](docs/security/threat-model.md) and [SECURITY.md](SECURITY.md).

## Tutorial

A step-by-step tutorial lives in [`docs/`](docs/index.md) (MkDocs Material):
[setup](docs/tutorial/01-setup.md) - [architecture](docs/tutorial/02-architecture.md) -
[Python service](docs/tutorial/03-python-model-service.md) - [Java service](docs/tutorial/04-java-service.md) -
[security](docs/tutorial/05-security.md) - [deploy and extend](docs/tutorial/06-deploy-and-extend.md)

```bash
pip install mkdocs-material && mkdocs serve   # http://localhost:8000
```

## Repository layout

```text
java/      Spring Boot service (domain, application, adapter, config)
python/    FastAPI model service (domain, application, adapters)
docs/      Tutorial, system design, ADRs, threat model, model card, roadmap
.github/   CI (Java, Python, CodeQL, docs, dependency review), Dependabot, templates
```

## Contributing

Contributions are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md) and the [Code of Conduct](CODE_OF_CONDUCT.md).

## License

[Apache License 2.0](LICENSE). Built by [Muhammad Saad Shafi](https://saadshafi.com) as part of [Enterprise AI Lab](https://github.com/SaadShafi/enterprise-ai-lab).
