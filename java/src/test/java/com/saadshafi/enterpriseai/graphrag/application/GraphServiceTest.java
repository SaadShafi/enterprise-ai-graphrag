package com.saadshafi.enterpriseai.graphrag.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.saadshafi.enterpriseai.graphrag.domain.model.Prediction;
import com.saadshafi.enterpriseai.graphrag.domain.model.RiskLevel;
import com.saadshafi.enterpriseai.graphrag.domain.model.GraphRequest;
import com.saadshafi.enterpriseai.graphrag.domain.model.GraphResult;
import com.saadshafi.enterpriseai.graphrag.domain.policy.RiskPolicy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GraphServiceTest {

    private final List<GraphResult> audited = new ArrayList<>();

    private GraphService serviceReturning(double score) {
        return new GraphService(
                request -> new Prediction(score, List.of("feature_a"), "test-1"),
                (request, result) -> audited.add(result),
                new RiskPolicy(0.5, 0.8));
    }

    @Test
    void classifiesHighScoresAsHighRiskAndAuditsTheDecision() {
        GraphResult result = serviceReturning(0.93).analyze(new GraphRequest("abc-123", Map.of("amount", 950.0)));

        assertThat(result.riskLevel()).isEqualTo(RiskLevel.HIGH);
        assertThat(result.modelVersion()).isEqualTo("test-1");
        assertThat(audited).containsExactly(result);
    }

    @Test
    void classifiesLowScoresAsLowRisk() {
        GraphResult result = serviceReturning(0.1).analyze(new GraphRequest("abc-123", Map.of()));

        assertThat(result.riskLevel()).isEqualTo(RiskLevel.LOW);
    }
}
