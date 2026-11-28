# Features and API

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
