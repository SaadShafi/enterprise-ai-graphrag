package com.saadshafi.enterpriseai.graphrag.domain.model;

import java.util.List;

/** Outcome returned to callers and written to the audit trail. */
public record GraphResult(
        String subjectId,
        double score,
        RiskLevel riskLevel,
        List<String> reasons,
        String modelVersion) {

    public GraphResult {
        reasons = reasons == null ? List.of() : List.copyOf(reasons);
    }
}
