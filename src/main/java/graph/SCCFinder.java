package graph.usecase;

import graph.common.Metrics;
import graph.domain.Graph;
import graph.domain.SCCResult;
import graph.domain.Edge;

import java.util.*;

public class SCCFinder {

    private final Metrics metrics;

    public SCCFinder(Metrics metrics) {
        this.metrics = metrics;
    }

    private int index;
    private int[] indices;
    private int[] lowlinks;
    private boolean[] onStack;
    private Stack<Integer> stack;
    private List<List<Integer>> components;

    public SCCResult findSCC(Graph graph) {
        int n = graph.getNodeCount();

        indices = new int[n];
        lowlinks = new int[n];
        onStack = new boolean[n];
        stack = new Stack<>();
        components = new ArrayList<>();

        Arrays.fill(indices, -1);
        index = 0;

        metrics.startTimer();

        for (int v = 0; v < n; v++) {
            if (indices[v] == -1) {
                strongConnect(graph, v);
            }
        }

        long elapsed = metrics.stopTimer();

        // Возвращаем только данные SCC; время — можешь печатать в Main
        return new SCCResult(components, buildCondensation(graph, components));
    }

    private void strongConnect(Graph graph, int v) {
        metrics.incrementDFSCount(); // track DFS entries

        indices[v] = index;
        lowlinks[v] = index;
        index++;

        stack.push(v);
        onStack[v] = true;

        for (Edge e : graph.getEdgesFrom(v)) {

            metrics.incrementEdgeTraversals(); // tarjan edge scan

            int w = e.getTo();

            if (indices[w] == -1) {
                strongConnect(graph, w);
                lowlinks[v] = Math.min(lowlinks[v], lowlinks[w]);
            } else if (onStack[w]) {
                lowlinks[v] = Math.min(lowlinks[v], indices[w]);
            }
        }

        // Root of SCC — flush stack
        if (lowlinks[v] == indices[v]) {
            List<Integer> comp = new ArrayList<>();

            while (true) {
                int w = stack.pop();
                onStack[w] = false;
                comp.add(w);

                if (w == v) break;
            }

            components.add(comp);
        }
    }

    private Graph buildCondensation(Graph graph, List<List<Integer>> components) {
        int compCount = components.size();
        Graph dag = new Graph(compCount, true);

        // Map original node → component id
        Map<Integer, Integer> nodeToComp = new HashMap<>();
        for (int compId = 0; compId < compCount; compId++) {
            for (int node : components.get(compId)) {
                nodeToComp.put(node, compId);
            }
        }

        // Build edges between components
        for (int compId = 0; compId < compCount; compId++) {
            for (int node : components.get(compId)) {
                for (Edge e : graph.getEdgesFrom(node)) {

                    int targetCid = nodeToComp.get(e.getTo());

                    if (compId != targetCid) {
                        dag.addEdge(compId, targetCid, e.getWeight());
                    }
                }
            }
        }

        return dag;
    }
}
