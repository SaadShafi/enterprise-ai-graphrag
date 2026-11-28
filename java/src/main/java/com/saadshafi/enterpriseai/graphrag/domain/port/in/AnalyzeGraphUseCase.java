package com.saadshafi.enterpriseai.graphrag.domain.port.in;

import com.saadshafi.enterpriseai.graphrag.domain.model.GraphRequest;
import com.saadshafi.enterpriseai.graphrag.domain.model.GraphResult;

/** Inbound port (driving side): what the outside world can ask this service to do. */
public interface AnalyzeGraphUseCase {

    GraphResult analyze(GraphRequest request);
}
