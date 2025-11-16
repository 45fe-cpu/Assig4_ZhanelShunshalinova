package graph.usecase;

import graph.common.Metrics;
import graph.domain.Graph;
import graph.domain.PathResult;
import graph.domain.Edge;

import java.util.*;

public class PathFinder {

    private final Metrics metrics;

    public PathFinder(Metrics metrics) {
        this.metrics = metrics;
    }

    /**
     * Computes shortest paths in a DAG using topological order.
     * This method follows standard DP relaxation over a DAG.
     */
    public PathResult findShortestPaths(Graph dag, int source, List<Integer> topoOrder) {
        int n = dag.getNodeCount();
        int[] dist = new int[n];
        int[] pred = new int[n];

        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(pred, -1);
        dist[source] = 0;

        metrics.startTimer();

        for (int node : topoOrder) {
            if (dist[node] != Integer.MAX_VALUE) {

                for (Edge edge : dag.getEdgesFrom(node)) {

                    metrics.incrementEdgeTraversals(); // count edges

                    int newDist = dist[node] + edge.getWeight();
                    if (newDist < dist[edge.getTo()]) {
                        dist[edge.getTo()] = newDist;
                        pred[edge.getTo()] = node;

                        metrics.incrementRelaxations(); // count relaxations
                    }
                }
            }
        }

        long time = metrics.stopTimer();

        // criticalPathLength = 0, because this method doesn’t compute actual path
        return new PathResult(dist, pred, new ArrayList<>(), 0, time);
    }

    /**
     * Computes longest paths by flipping weights and reusing shortest-path logic.
     */
    public PathResult findLongestPaths(Graph dag, int source, List<Integer> topoOrder) {

        Graph inverted = invertWeights(dag);
        PathResult result = findShortestPaths(inverted, source, topoOrder);

        // Restore real longest distances
        for (int i = 0; i < result.distances.length; i++) {
            if (result.distances[i] != Integer.MAX_VALUE) {
                result.distances[i] = -result.distances[i];
            }
        }

        return result;
    }

    /**
     * Computes the critical (longest) path in a DAG by trying all possible sources.
     */
    public PathResult findCriticalPath(Graph dag, List<Integer> topoOrder) {

        int maxLength = Integer.MIN_VALUE;
        int[] bestDistances = null;
        int[] bestPred = null;
        List<Integer> bestPath = new ArrayList<>();

        metrics.startTimer();

        for (int source = 0; source < dag.getNodeCount(); source++) {
            PathResult result = findLongestPaths(dag, source, topoOrder);

            for (int target = 0; target < dag.getNodeCount(); target++) {
                if (result.distances[target] != Integer.MAX_VALUE &&
                        result.distances[target] > maxLength) {

                    maxLength = result.distances[target];
                    bestDistances = result.distances.clone();
                    bestPred = result.predecessors.clone();
                    bestPath = reconstructPath(target, bestPred);
                }
            }
        }

        long time = metrics.stopTimer();

        // ✔ FIX: now we pass 5 arguments (added time)
        return new PathResult(bestDistances, bestPred, bestPath, maxLength, time);
    }

    /**
     * Reconstructs path from predecessor tree.
     */
    public List<Integer> reconstructPath(int target, int[] predecessors) {
        List<Integer> path = new ArrayList<>();

        for (int node = target; node != -1; node = predecessors[node]) {
            path.add(node);
        }

        Collections.reverse(path);
        return path;
    }

    /**
     * Creates a graph with inverted edge weights (useful for longest-path logic).
     */
    private Graph invertWeights(Graph graph) {
        Graph inverted = new Graph(graph.getNodeCount(), graph.isDirected());

        for (int i = 0; i < graph.getNodeCount(); i++) {
            for (Edge edge : graph.getEdgesFrom(i)) {
                inverted.addEdge(edge.getFrom(), edge.getTo(), -edge.getWeight());
            }
        }

        return inverted;
    }
}
