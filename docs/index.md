# GraphRAG Knowledge Assistant

**Project 14 of 16 in [Enterprise AI Lab](https://github.com/SaadShafi/enterprise-ai-lab)** - RAG - lead language: **Both**

Knowledge-graph-augmented retrieval for multi-hop questions, compared against plain RAG.

## What you will build

**Java**

- LangChain4j service querying Neo4j (Cypher + vector search)
- Entity APIs

**Python**

- LLM entity and relation extraction
- Graph building, community summaries, evaluation vs plain RAG

## Architecture at a glance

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

Start with the [tutorial](tutorial/01-setup.md).
