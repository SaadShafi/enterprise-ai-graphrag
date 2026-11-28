package com.saadshafi.enterpriseai.graphrag.domain.graph;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class CypherQueryTest {

    @Test
    void valuesAreBoundAsParameters() {
        var q = CypherQuery.shortestPath("Ayesha Rahman", "QuickPay Wallet", 4);
        assertThat(q.text()).doesNotContain("Ayesha").contains("$from", "$to", "*..4");
        assertThat(q.parameters()).containsEntry("from", "Ayesha Rahman");
    }

    @Test
    void rejectsInjectionAttempts() {
        assertThatThrownBy(() -> CypherQuery.neighbours("x}) DETACH DELETE n //", null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CypherQuery.neighbours("Indus", "OWNS]->() DELETE n"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CypherQuery.shortestPath("a", "b", 99)).isInstanceOf(IllegalArgumentException.class);
        assertThat(CypherQuery.neighbours("Indus Digital Bank", "OWNS").text()).contains("[r:OWNS]");
    }
}
