package com.saadshafi.enterpriseai.graphrag.adapter.in.web;

import com.saadshafi.enterpriseai.graphrag.domain.graph.CypherQuery;
import com.saadshafi.enterpriseai.graphrag.domain.graph.GraphPort;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/graph")
public class GraphPathController {

    private final GraphPort graph;

    public GraphPathController(GraphPort graph) {
        this.graph = graph;
    }

    @GetMapping("/path")
    public PathView path(@RequestParam String from, @RequestParam String to,
            @RequestParam(defaultValue = "4") int maxHops) {
        CypherQuery query = CypherQuery.shortestPath(from, to, maxHops); // validates input
        List<GraphPort.Hop> hops = graph.shortestPath(from, to, maxHops).orElse(List.of());
        return new PathView(from, to, hops.size(), hops, query.text());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String invalid(IllegalArgumentException ex) {
        return ex.getMessage();
    }

    public record PathView(String from, String to, int hops, List<GraphPort.Hop> path, String cypher) {
    }
}
