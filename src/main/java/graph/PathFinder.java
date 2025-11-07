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

                    metrics.incrementEdgeTraversals(); // считаем обходы рёбер

                    int newDist = dist[node] + edge.getWeight();
                    if (newDist < dist[edge.getTo()]) {
                        dist[edge.getTo()] = newDist;
                        pred[edge.getTo()] = node;

                        metrics.incrementRelaxations(); // добавляем relaxations
                    }
                }
            }
        }

        long time = metrics.stopTimer();

        return new PathResult(dist, pred, new ArrayList<>(), 0, time);
    }


    public PathResult findLongestPaths(Graph dag, int source, List<Integer> topoOrder) {

        Graph inverted = invertWeights(dag);
        PathResult result = findShortestPaths(inverted, source, topoOrder);

        // Обратно инвертируем веса
        for (int i = 0; i < result.distances.length; i++) {
            if (result.distances[i] != Integer.MAX_VALUE) {
                result.distances[i] = -result.distances[i];
            }
        }

        return result;
    }


    public PathResult findCriticalPath(Graph dag, List<Integer> topoOrder) {

        int maxLength = Integer.MIN_VALUE;
        int[] bestDistances = null;
        int[] bestPred = null;
        List<Integer> bestPath = new ArrayList<>();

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

        return new PathResult(bestDistances, bestPred, bestPath, maxLength);
    }


    public List<Integer> reconstructPath(int target, int[] predecessors) {
        List<Integer> path = new ArrayList<>();

        for (int node = target; node != -1; node = predecessors[node]) {
            path.add(node);
        }

        Collections.reverse(path);
        return path;
    }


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
