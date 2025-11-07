package graph.application;

import graph.domain.Graph;
import graph.domain.PathResult;
import java.util.*;

public class PathFinder {

    public PathResult findShortestPaths(Graph dag, int source, List<Integer> topoOrder) {
        int n = dag.getNodeCount();
        int[] dist = new int[n];
        int[] pred = new int[n];

        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(pred, -1);
        dist[source] = 0;

        for (int node : topoOrder) {
            if (dist[node] != Integer.MAX_VALUE) {
                for (Edge edge : dag.getEdgesFrom(node)) {
                    int newDist = dist[node] + edge.weight;
                    if (newDist < dist[edge.to]) {
                        dist[edge.to] = newDist;
                        pred[edge.to] = node;
                    }
                }
            }
        }

        return new PathResult(dist, pred, new ArrayList<>(), 0);
    }

    public PathResult findLongestPaths(Graph dag, int source, List<Integer> topoOrder) {
        Graph inverted = invertWeights(dag);
        PathResult result = findShortestPaths(inverted, source, topoOrder);

        for (int i = 0; i < result.distances.length; i++) {
            if (result.distances[i] != Integer.MAX_VALUE) {
                result.distances[i] = -result.distances[i];
            }
        }

        return result;
    }

    public PathResult findCriticalPath(Graph dag, List<Integer> topoOrder) {
        int maxLength = Integer.MIN_VALUE;
        List<Integer> criticalPath = new ArrayList<>();
        int[] bestDistances = new int[dag.getNodeCount()];
        int[] bestPred = new int[dag.getNodeCount()];

        for (int source = 0; source < dag.getNodeCount(); source++) {
            PathResult result = findLongestPaths(dag, source, topoOrder);

            for (int target = 0; target < dag.getNodeCount(); target++) {
                if (result.distances[target] != Integer.MAX_VALUE &&
                        result.distances[target] > maxLength) {
                    maxLength = result.distances[target];
                    bestDistances = result.distances.clone();
                    bestPred = result.predecessors.clone();
                    criticalPath = reconstructPath(target, bestPred);
                }
            }
        }

        return new PathResult(bestDistances, bestPred, criticalPath, maxLength);
    }

    private Graph invertWeights(Graph graph) {
        Graph inverted = new Graph(graph.getNodeCount(), graph.isDirected());

        for (int i = 0; i < graph.getNodeCount(); i++) {
            for (Edge edge : graph.getEdgesFrom(i)) {
                inverted.addEdge(edge.from, edge.to, -edge.weight);
            }
        }

        return inverted;
    }

    private List<Integer> reconstructPath(int target, int[] predecessors) {
        List<Integer> path = new ArrayList<>();
        if (predecessors[target] == -1 && target != 0) {
            return path;
        }

        for (int node = target; node != -1; node = predecessors[node]) {
            path.add(node);
        }
        Collections.reverse(path);
        return path;
    }
}