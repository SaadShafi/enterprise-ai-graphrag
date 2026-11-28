package com.saadshafi.enterpriseai.graphrag.domain.port.out;

import com.saadshafi.enterpriseai.graphrag.domain.model.Prediction;
import com.saadshafi.enterpriseai.graphrag.domain.model.GraphRequest;

/** Outbound port (driven side): any model runtime (Python service, ONNX, DJL) can implement it. */
@FunctionalInterface
public interface ModelInferencePort {

    Prediction predict(GraphRequest request);
}
