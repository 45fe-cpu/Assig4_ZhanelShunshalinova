package graph.usecase;

import graph.common.Metrics;
import graph.domain.Graph;
import graph.domain.PathResult;

import org.junit.Test;
import java.util.*;

import static org.junit.Assert.*;

public class PathFinderTest {

    @Test
    public void testShortestPathsDAG() {
        Graph g = new Graph(4, true);
        g.addEdge(0, 1, 2);
        g.addEdge(1, 2, 3);
        g.addEdge(0, 2, 10);

        List<Integer> topo = Arrays.asList(0, 1, 2);

        PathFinder pf = new PathFinder(new Metrics());
        PathResult r = pf.findShortestPaths(g, 0, topo);

        assertEquals(0, r.distances[0]);
        assertEquals(2, r.distances[1]);
        assertEquals(5, r.distances[2]);

        // Reconstruct path 0 -> 1 -> 2
        List<Integer> path = Arrays.asList(0, 1, 2);
        assertEquals(path, pf.reconstructPath(2, r.predecessors));
    }

    @Test
    public void testLongestPathsViaInversion() {
        Graph g = new Graph(3, true);
        g.addEdge(0, 1, 5);
        g.addEdge(1, 2, 7);

        List<Integer> topo = Arrays.asList(0, 1, 2);

        PathFinder pf = new PathFinder(new Metrics());
        PathResult r = pf.findLongestPaths(g, 0, topo);

        assertEquals(0, r.distances[0]);
        assertEquals(5, r.distances[1]);
        assertEquals(12, r.distances[2]);
    }

    @Test
    public void testCriticalPath() {
        // Longest path should be 0 → 1 → 2 = 2 + 3 = 5
        Graph g = new Graph(3, true);
        g.addEdge(0, 1, 2);
        g.addEdge(1, 2, 3);
        g.addEdge(0, 2, 4); // shorter direct

        List<Integer> topo = Arrays.asList(0, 1, 2);

        PathFinder pf = new PathFinder(new Metrics());
        PathResult r = pf.findCriticalPath(g, topo);

        assertEquals(Arrays.asList(0, 1, 2), r.criticalPath);
        assertEquals(5, r.criticalPathLength);
    }
}
