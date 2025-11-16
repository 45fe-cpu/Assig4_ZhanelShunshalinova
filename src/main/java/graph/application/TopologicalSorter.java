package graph.application;

import graph.domain.Graph;
import java.util.*;

public class TopologicalSorter {

    public List<Integer> topologicalSort(Graph dag) {
        int n = dag.getNodeCount();
        int[] inDegree = new int[n];

        for (int i = 0; i < n; i++) {
            for (Edge edge : dag.getEdgesFrom(i)) {
                inDegree[edge.to]++;
            }
        }

        Queue<Integer> queue = new LinkedList<>();
        for (int i = 0; i < n; i++) {
            if (inDegree[i] == 0) {
                queue.add(i);
            }
        }

        List<Integer> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            int u = queue.poll();
            result.add(u);

            for (Edge edge : dag.getEdgesFrom(u)) {
                inDegree[edge.to]--;
                if (inDegree[edge.to] == 0) {
                    queue.add(edge.to);
                }
            }
        }

        return result;
    }
}