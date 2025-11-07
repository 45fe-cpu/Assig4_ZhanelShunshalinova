package graph.domain;

import java.util.*;

public class Graph {
    private final int nodeCount;
    private final List<List<Edge>> adjacencyList;
    private final boolean directed;

    public Graph(int nodeCount, boolean directed) {
        this.nodeCount = nodeCount;
        this.directed = directed;
        this.adjacencyList = new ArrayList<>();
        for (int i = 0; i < nodeCount; i++) {
            adjacencyList.add(new ArrayList<>());
        }
    }

    public void addEdge(int from, int to, int weight) {
        adjacencyList.get(from).add(new Edge(from, to, weight));
        if (!directed) {
            adjacencyList.get(to).add(new Edge(to, from, weight));
        }
    }

    public List<Edge> getEdgesFrom(int node) {
        return adjacencyList.get(node);
    }

    public int getNodeCount() { return nodeCount; }
    public boolean isDirected() { return directed; }

    public List<Edge> getAllEdges() {
        List<Edge> allEdges = new ArrayList<>();
        for (List<Edge> edges : adjacencyList) {
            allEdges.addAll(edges);
        }
        return allEdges;
    }
}