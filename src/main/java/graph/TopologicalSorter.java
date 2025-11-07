package graph.usecase;

import graph.common.Metrics;
import graph.domain.Graph;
import graph.domain.Edge;

import java.util.*;

public class TopologicalSorter {

    private final Metrics metrics;

    public TopologicalSorter(Metrics metrics) {
        this.metrics = metrics;
    }

    /**
     * Kahn's algorithm for topological ordering of a DAG.
     */
    public List<Integer> topologicalSort(Graph dag) {
        int n = dag.getNodeCount();
        int[] inDegree = new int[n];

        // Compute initial in-degrees
        for (int i = 0; i < n; i++) {
            for (Edge e : dag.getEdgesFrom(i)) {
                inDegree[e.getTo()]++;
            }
        }

        Queue<Integer> q = new LinkedList<>();

        // Seed queue with zero in-degree nodes
        for (int i = 0; i < n; i++) {
            if (inDegree[i] == 0) {
                q.add(i);
                metrics.incrementQueueOperations(); // enqueue
            }
        }

        metrics.startTimer();

        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.poll();
            metrics.incrementQueueOperations(); // dequeue

            order.add(u);

            // Decrement in-degree of neighbors
            for (Edge e : dag.getEdgesFrom(u)) {
                inDegree[e.getTo()]--;
                if (inDegree[e.getTo()] == 0) {
                    q.add(e.getTo());
                    metrics.incrementQueueOperations(); // enqueue
                }
            }
        }

        long elapsed = metrics.stopTimer();
        // Time can be read from metrics.get...() in Main if needed

        return order;
    }
}
