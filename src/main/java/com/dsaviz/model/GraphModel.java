package com.dsaviz.model;

import java.util.*;

/**
 * Undirected graph stored as an adjacency list (Map<node, Set<neighbor>>).
 * Nodes are plain ints (0..n-1) with fixed layout coordinates assigned by
 * the visualizer, not the model -- keeping "what the graph contains" fully
 * separate from "where it's drawn" (Model-View separation).
 */
public class GraphModel {

    private final Map<Integer, Set<Integer>> adj = new LinkedHashMap<>();

    public void addNode(int id) {
        adj.putIfAbsent(id, new LinkedHashSet<>());
    }

    public void addEdge(int a, int b) {
        addNode(a);
        addNode(b);
        adj.get(a).add(b);
        adj.get(b).add(a);
    }

    public Set<Integer> nodes() { return adj.keySet(); }
    public Set<Integer> neighbors(int node) { return adj.getOrDefault(node, Collections.emptySet()); }

    public List<GraphStep> bfs(int start) {
        List<GraphStep> steps = new ArrayList<>();
        Set<Integer> visited = new LinkedHashSet<>();
        Queue<Integer> queue = new LinkedList<>();
        queue.add(start);
        visited.add(start);
        steps.add(new GraphStep(new LinkedHashSet<>(visited), start, null, "Enqueue start node " + start));

        while (!queue.isEmpty()) {
            int cur = queue.poll();
            steps.add(new GraphStep(new LinkedHashSet<>(visited), cur, null, "Dequeue and visit node " + cur));
            for (int neighbor : neighbors(cur)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                    steps.add(new GraphStep(new LinkedHashSet<>(visited), cur, neighbor,
                            "Discovered " + neighbor + " via " + cur + " -- enqueue"));
                }
            }
        }
        return steps;
    }

    public List<GraphStep> dfs(int start) {
        List<GraphStep> steps = new ArrayList<>();
        Set<Integer> visited = new LinkedHashSet<>();
        dfsRec(start, visited, steps);
        return steps;
    }

    private void dfsRec(int node, Set<Integer> visited, List<GraphStep> steps) {
        visited.add(node);
        steps.add(new GraphStep(new LinkedHashSet<>(visited), node, null, "Visit node " + node + " (push on call stack)"));
        for (int neighbor : neighbors(node)) {
            if (!visited.contains(neighbor)) {
                steps.add(new GraphStep(new LinkedHashSet<>(visited), node, neighbor,
                        "Recurse into unvisited neighbor " + neighbor));
                dfsRec(neighbor, visited, steps);
            }
        }
    }

    public void clear() { adj.clear(); }
}
