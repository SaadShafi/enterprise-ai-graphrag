package com.saadshafi.enterpriseai.graphrag.domain.graph;

import java.util.List;
import java.util.Optional;

/** Outbound port: Neo4j in production, in-memory for tests and local runs. */
public interface GraphPort {

    record Hop(String source, String relation, String target, String evidence) {
    }

    Optional<List<Hop>> shortestPath(String from, String to, int maxHops);
}
