package graph.app;

import graph.adapter.GraphLoader;
import graph.common.Metrics;
import graph.domain.Graph;
import graph.domain.PathResult;
import graph.domain.SCCResult;
import graph.usecase.PathFinder;
import graph.usecase.SCCFinder;
import graph.usecase.TopologicalSorter;
import graph.infrastructure.DataGenerator;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {

    public static void main(String[] args) {
        try {
            System.out.println("=== Smart City Scheduling ===\n");

            // Optional: generate synthetic datasets for experiments
            DataGenerator generator = new DataGenerator();
            generator.generateAllDatasets();

            // Load primary task graph
            GraphLoader loader = new GraphLoader();
            Graph graph = loader.loadFromJson("data/tasks.json");
            int sourceNode = loadSourceFromJson("data/tasks.json");

            System.out.println("Loaded graph: " + graph.getNodeCount() + " nodes, "
                    + graph.getAllEdges().size() + " edges");
            System.out.println("Configured source task: " + sourceNode + "\n");

            // Metrics instances per algorithm
            Metrics sccMetrics = new Metrics();
            Metrics topoMetrics = new Metrics();
            Metrics pathMetrics = new Metrics();

            // 1) Strongly Connected Components
            System.out.println("1. STRONGLY CONNECTED COMPONENTS (Tarjan):");
            SCCFinder sccFinder = new SCCFinder(sccMetrics);
            SCCResult sccResult = sccFinder.findSCC(graph);

            System.out.println("   Components found: " + sccResult.components.size());
            for (int i = 0; i < sccResult.components.size(); i++) {
                List<Integer> comp = sccResult.components.get(i);
                System.out.println("   Component " + i + ": " + comp + " (size: " + comp.size() + ")");
            }

            // 2) Topological order of condensation DAG
            System.out.println("\n2. TOPOLOGICAL ORDER OF CONDENSATION DAG:");
            TopologicalSorter topoSorter = new TopologicalSorter(topoMetrics);
            List<Integer> componentOrder = topoSorter.topologicalSort(sccResult.condensationGraph);
            System.out.println("   Component order: " + componentOrder);

            // Derive order of original tasks after SCC compression
            List<Integer> taskOrder = new ArrayList<>();
            for (int compId : componentOrder) {
                taskOrder.addAll(sccResult.components.get(compId));
            }
            System.out.println("   Derived task order (compressed SCCs): " + taskOrder);

            // Map source task to its SCC index in condensation graph
            int sourceComponent = findComponentForNode(sccResult.components, sourceNode);
            System.out.println("   Source component (for DAG paths): " + sourceComponent);

            // 3) Shortest and longest paths on condensation DAG
            System.out.println("\n3. SHORTEST / LONGEST PATHS ON DAG (CONDENSATION GRAPH):");
            PathFinder pathFinder = new PathFinder(pathMetrics);

            // Shortest paths from source component
            PathResult shortest = pathFinder.findShortestPaths(
                    sccResult.condensationGraph,
                    sourceComponent,
                    componentOrder
            );

            System.out.println("   Shortest distances from component " + sourceComponent + ":");
            for (int i = 0; i < shortest.distances.length; i++) {
                String dist = (shortest.distances[i] == Integer.MAX_VALUE)
                        ? "∞"
                        : String.valueOf(shortest.distances[i]);
                System.out.println("     to " + i + ": " + dist);
            }

            // Reconstruct one shortest path to the farthest reachable component
            int farthestTarget = findFarthestReachable(shortest.distances, sourceComponent);
            if (farthestTarget != -1) {
                List<Integer> shortestPath = buildPath(farthestTarget, shortest.predecessors);
                System.out.println("   One shortest path (components) from "
                        + sourceComponent + " to " + farthestTarget + ": " + shortestPath);
            } else {
                System.out.println("   No reachable targets from source component.");
            }

            // Critical path (longest path in DAG)
            PathResult critical = pathFinder.findCriticalPath(
                    sccResult.condensationGraph,
                    componentOrder
            );
            System.out.println("\n   Critical path (components): " + critical.criticalPath);
            System.out.println("   Critical path length: " + critical.criticalPathLength);

            // Metrics summary
            System.out.println("\n4. METRICS SUMMARY:");
            System.out.println("   SCC -> DFS visits: " + sccMetrics.getDfsVisits()
                    + ", edge scans: " + sccMetrics.getEdgeTraversals());
            System.out.println("   Topo -> queue ops: " + topoMetrics.getQueueOperations());
            System.out.println("   Paths -> edge scans: " + pathMetrics.getEdgeTraversals());

            System.out.println("\n=== EXECUTION COMPLETE ===");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Extracts "source" field from JSON file.
    private static int loadSourceFromJson(String filePath) {
        try {
            String content = new String(Files.readAllBytes(Paths.get(filePath)));
            Pattern pattern = Pattern.compile("\"source\"\\s*:\\s*(\\d+)");
            Matcher matcher = pattern.matcher(content);
            if (matcher.find()) {
                return Integer.parseInt(matcher.group(1));
            }
        } catch (Exception ignored) {
            // Fallback below
        }
        // Default fallback if source not present or parse failed
        return 0;
    }

    // Finds which SCC component contains the given node.
    private static int findComponentForNode(List<List<Integer>> components, int node) {
        for (int compId = 0; compId < components.size(); compId++) {
            if (components.get(compId).contains(node)) {
                return compId;
            }
        }
        return 0; // fallback
    }

    // Reconstructs path from predecessors array.
    private static List<Integer> buildPath(int target, int[] predecessors) {
        List<Integer> path = new ArrayList<>();
        int cur = target;
        while (cur != -1) {
            path.add(cur);
            cur = predecessors[cur];
        }
        Collections.reverse(path);
        return path;
    }

    // Picks a reachable target with the largest finite distance.
    private static int findFarthestReachable(int[] distances, int source) {
        int best = -1;
        int bestDist = Integer.MIN_VALUE;
        for (int i = 0; i < distances.length; i++) {
            if (i == source) continue;
            if (distances[i] != Integer.MAX_VALUE && distances[i] > bestDist) {
                bestDist = distances[i];
                best = i;
            }
        }
        return best;
    }
}
