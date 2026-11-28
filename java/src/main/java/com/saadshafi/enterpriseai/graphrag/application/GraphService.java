package com.saadshafi.enterpriseai.graphrag.application;

import com.saadshafi.enterpriseai.graphrag.domain.model.Prediction;
import com.saadshafi.enterpriseai.graphrag.domain.model.GraphRequest;
import com.saadshafi.enterpriseai.graphrag.domain.model.GraphResult;
import com.saadshafi.enterpriseai.graphrag.domain.policy.RiskPolicy;
import com.saadshafi.enterpriseai.graphrag.domain.port.in.AnalyzeGraphUseCase;
import com.saadshafi.enterpriseai.graphrag.domain.port.out.AuditPort;
import com.saadshafi.enterpriseai.graphrag.domain.port.out.ModelInferencePort;
import java.util.Objects;

/**
 * Application service (use case). Framework-free: it only knows ports, which keeps it
 * testable without Spring and lets adapters be swapped (Adapter + Strategy patterns).
 */
public final class GraphService implements AnalyzeGraphUseCase {

    private final ModelInferencePort inference;
    private final AuditPort audit;
    private final RiskPolicy policy;

    public GraphService(ModelInferencePort inference, AuditPort audit, RiskPolicy policy) {
        this.inference = Objects.requireNonNull(inference);
        this.audit = Objects.requireNonNull(audit);
        this.policy = Objects.requireNonNull(policy);
    }

    @Override
    public GraphResult analyze(GraphRequest request) {
        Prediction prediction = inference.predict(request);
        GraphResult result = new GraphResult(
                request.subjectId(),
                prediction.score(),
                policy.classify(prediction.score()),
                prediction.reasons(),
                prediction.modelVersion());
        audit.record(request, result);
        return result;
    }
}
