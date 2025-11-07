package graph.domain;

import java.util.List;

public class SCCResult {
    public final List<List<Integer>> components;
    public final Graph condensationGraph;

    public SCCResult(List<List<Integer>> components, Graph condensationGraph) {
        this.components = components;
        this.condensationGraph = condensationGraph;
    }
}