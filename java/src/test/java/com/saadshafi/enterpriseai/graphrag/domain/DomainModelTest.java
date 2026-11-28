package com.saadshafi.enterpriseai.graphrag.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.saadshafi.enterpriseai.graphrag.domain.model.Prediction;
import com.saadshafi.enterpriseai.graphrag.domain.model.RiskLevel;
import com.saadshafi.enterpriseai.graphrag.domain.model.GraphRequest;
import com.saadshafi.enterpriseai.graphrag.domain.policy.RiskPolicy;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DomainModelTest {

    @Test
    void rejectsBlankSubject() {
        assertThatThrownBy(() -> new GraphRequest(" ", Map.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNonFiniteFeatures() {
        assertThatThrownBy(() -> new GraphRequest("id-1", Map.of("x", Double.NaN)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsScoresOutsideUnitInterval() {
        assertThatThrownBy(() -> new Prediction(1.5, List.of(), "v"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void policyAppliesThresholds() {
        RiskPolicy policy = new RiskPolicy(0.5, 0.8);
        assertThat(policy.classify(0.49)).isEqualTo(RiskLevel.LOW);
        assertThat(policy.classify(0.5)).isEqualTo(RiskLevel.MEDIUM);
        assertThat(policy.classify(0.8)).isEqualTo(RiskLevel.HIGH);
    }

    @Test
    void policyRejectsInvalidThresholds() {
        assertThatThrownBy(() -> new RiskPolicy(0.9, 0.2)).isInstanceOf(IllegalArgumentException.class);
    }
}
