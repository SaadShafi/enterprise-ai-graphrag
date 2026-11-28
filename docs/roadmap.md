# Next steps: GraphRAG Knowledge Assistant

The core of this project is implemented and tested (see [Features and API](features.md)).
These are the production upgrades planned next:

- [ ] Train on the full public dataset (Public company filings, Wikipedia subsets) and publish metrics in the model card
- [ ] Target architecture at scale: Graph built offline; a query router picks graph traversal, vector search or both.
- [ ] Observability: OpenTelemetry traces, Grafana dashboards, load-test results
- [ ] Hardening: rate limiting, signed model artifacts, SBOM and signed releases
- [ ] Demo video and a hosted live demo

## Target stack

- Neo4j (graph + vector index)
- LangChain4j
- LangGraph
- Microsoft GraphRAG / custom pipeline
