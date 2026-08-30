package com.dsaviz.model;

import java.util.Set;

public class GraphStep extends Step {
    private final Set<Integer> visited;
    private final int current; // node currently being visited, -1 if none
    private final Integer frontierEdgeTo; // node just discovered via current, or null

    public GraphStep(Set<Integer> visited, int current, Integer frontierEdgeTo, String description) {
        super(description);
        this.visited = visited;
        this.current = current;
        this.frontierEdgeTo = frontierEdgeTo;
    }

    public Set<Integer> getVisited() { return visited; }
    public int getCurrent() { return current; }
    public Integer getFrontierEdgeTo() { return frontierEdgeTo; }
}
