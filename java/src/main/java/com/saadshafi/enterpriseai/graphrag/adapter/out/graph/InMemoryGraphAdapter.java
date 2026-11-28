package com.saadshafi.enterpriseai.graphrag.adapter.out.graph;

import com.saadshafi.enterpriseai.graphrag.domain.graph.GraphPort;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

/** BFS over an in-memory edge list; mirrors Cypher shortestPath semantics (undirected). */
@Component
public class InMemoryGraphAdapter implements GraphPort {

    private final List<Hop> edges = new CopyOnWriteArrayList<>(List.of(
            new Hop("Ayesha Rahman", "CEO_OF", "Indus Digital Bank", "Ayesha Rahman is the CEO of Indus Digital Bank."),
            new Hop("Indus Digital Bank", "ACQUIRED", "PayLink Solutions", "Indus Digital Bank acquired PayLink Solutions."),
            new Hop("PayLink Solutions", "OWNS", "QuickPay Wallet", "PayLink Solutions owns QuickPay Wallet.")));

    public void add(Hop hop) {
        edges.add(hop);
    }

    @Override
    public Optional<List<Hop>> shortestPath(String from, String to, int maxHops) {
        record State(String node, List<Hop> path) {
        }
        ArrayDeque<State> queue = new ArrayDeque<>();
        Set<String> seen = new HashSet<>(Set.of(from));
        queue.add(new State(from, List.of()));
        while (!queue.isEmpty()) {
            State s = queue.poll();
            if (s.node().equals(to)) {
                return Optional.of(s.path());
            }
            if (s.path().size() >= maxHops) {
                continue;
            }
            for (Hop h : edges) {
                String next = h.source().equals(s.node()) ? h.target() : h.target().equals(s.node()) ? h.source() : null;
                if (next != null && seen.add(next)) {
                    List<Hop> path = new ArrayList<>(s.path());
                    path.add(h);
                    queue.add(new State(next, List.copyOf(path)));
                }
            }
        }
        return Optional.empty();
    }
}
