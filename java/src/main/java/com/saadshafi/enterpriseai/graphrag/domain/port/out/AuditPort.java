package com.saadshafi.enterpriseai.graphrag.domain.port.out;

import com.saadshafi.enterpriseai.graphrag.domain.model.GraphRequest;
import com.saadshafi.enterpriseai.graphrag.domain.model.GraphResult;

/** Outbound port for the audit trail (log, database or event store). */
@FunctionalInterface
public interface AuditPort {

    void record(GraphRequest request, GraphResult result);
}
