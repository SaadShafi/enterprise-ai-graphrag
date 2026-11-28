package com.saadshafi.enterpriseai.graphrag.domain.graph;

import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Injection-safe Cypher: values are always bound parameters; labels and relationship types
 * (which Cypher cannot parameterise) must come from an allow-list.
 */
public record CypherQuery(String text, Map<String, Object> parameters) {

    public static final Set<String> RELATIONSHIPS = Set.of("CEO_OF", "ACQUIRED", "OWNS", "SUBSIDIARY_OF",
            "HEADQUARTERED_IN", "SUPPLIES", "PARTNERED_WITH", "INVESTED_IN");
    private static final Pattern SAFE_NAME = Pattern.compile("[\\p{L}0-9 .&'-]{1,120}");

    public CypherQuery {
        parameters = Map.copyOf(parameters);
    }

    static String requireName(String value) {
        if (value == null || !SAFE_NAME.matcher(value).matches()) {
            throw new IllegalArgumentException("invalid entity name");
        }
        return value;
    }

    public static CypherQuery neighbours(String entity, String relationship) {
        String rel = "";
        if (relationship != null) {
            if (!RELATIONSHIPS.contains(relationship)) {
                throw new IllegalArgumentException("relationship not allowed: " + relationship);
            }
            rel = ":" + relationship;
        }
        return new CypherQuery("MATCH (e:Entity {name: $name})-[r" + rel + "]-(n:Entity) "
                + "RETURN e.name AS source, type(r) AS relation, n.name AS target, r.evidence AS evidence LIMIT 50",
                Map.of("name", requireName(entity)));
    }

    public static CypherQuery shortestPath(String from, String to, int maxHops) {
        if (maxHops < 1 || maxHops > 6) {
            throw new IllegalArgumentException("maxHops must be 1-6");
        }
        return new CypherQuery("MATCH p = shortestPath((a:Entity {name: $from})-[*.." + maxHops
                + "]-(b:Entity {name: $to})) RETURN [r IN relationships(p) | "
                + "[startNode(r).name, type(r), endNode(r).name, r.evidence]] AS hops",
                Map.of("from", requireName(from), "to", requireName(to)));
    }
}
