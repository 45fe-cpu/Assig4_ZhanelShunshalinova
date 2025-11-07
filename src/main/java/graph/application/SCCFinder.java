package graph.application;

import graph.domain.Graph;
import graph.domain.SCCResult;
import java.util.*;

public class SCCFinder {
    private int index;
    private int[] indices;
    private int[] lowlinks;
    private boolean[] onStack;
    private Stack<Integer> stack;
    private List<List<Integer>> components;

    public SCCResult findSCC(Graph graph) {
        List<List<Integer>> components = tarjanSCC(graph);
        Graph condensation = buildCondensation(graph, components);
        return new SCCResult(components, condensation);
    }

    private List<List<Integer>> tarjanSCC(Graph graph) {
        int n = graph.getNodeCount();
        indices = new int[n];
        lowlinks = new int[n];
        onStack = new boolean[n];
        stack = new Stack<>();
        components = new ArrayList<>();

        Arrays.fill(indices, -1);
        index = 0;

        for (int i = 0; i < n; i++) {
            if (indices[i] == -1) {
                strongConnect(graph, i);
            }
        }

        return components;
    }

    private void strongConnect(Graph graph, int v) {
        indices[v] = index;
        lowlinks[v] = index;
        index++;
        stack.push(v);
        onStack[v] = true;

        for (Edge edge : graph.getEdgesFrom(v)) {
            int w = edge.to;
            if (indices[w] == -1) {
                strongConnect(graph, w);
                lowlinks[v] = Math.min(lowlinks[v], lowlinks[w]);
            } else if (onStack[w]) {
                lowlinks[v] = Math.min(lowlinks[v], indices[w]);
            }
        }

        if (lowlinks[v] == indices[v]) {
            List<Integer> component = new ArrayList<>();
            int w;
            do {
                w = stack.pop();
                onStack[w] = false;
                component.add(w);
            } while (w != v);
            components.add(component);
        }
    }

    private Graph buildCondensation(Graph graph, List<List<Integer>> components) {
        Graph condensation = new Graph(components.size(), true);
        Map<Integer, Integer> nodeToComponent = new HashMap<>();

        for (int compId = 0; compId < components.size(); compId++) {
            for (int node : components.get(compId)) {
                nodeToComponent.put(node, compId);
            }
        }

        for (int compId = 0; compId < components.size(); compId++) {
            for (int node : components.get(compId)) {
                for (Edge edge : graph.getEdgesFrom(node)) {
                    int targetComp = nodeToComponent.get(edge.to);
                    if (compId != targetComp) {
                        condensation.addEdge(compId, targetComp, edge.weight);
                    }
                }
            }
        }

        return condensation;
    }
}