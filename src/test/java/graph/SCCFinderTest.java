package graph.usecase;

import graph.common.Metrics;
import graph.domain.Graph;
import graph.domain.SCCResult;

import org.junit.Test;
import java.util.*;

import static org.junit.Assert.*;

public class SCCFinderTest {

    @Test
    public void testSimpleCycleSCC() {
        Graph g = new Graph(3, true);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);
        g.addEdge(2, 0, 1); // full cycle

        SCCFinder finder = new SCCFinder(new Metrics());
        SCCResult result = finder.findSCC(g);

        // Expect exactly one SCC of size 3
        assertEquals(1, result.components.size());
        assertEquals(3, result.components.get(0).size());
    }

    @Test
    public void testAcyclicSCC() {
        Graph g = new Graph(4, true);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);
        g.addEdge(2, 3, 1);

        SCCFinder finder = new SCCFinder(new Metrics());
        SCCResult result = finder.findSCC(g);

        // Each node should be its own SCC
        assertEquals(4, result.components.size());
    }

    @Test
    public void testCondensationGraphEdges() {
        // SCCs: {0,1} form a cycle; {2} is standalone
        Graph g = new Graph(3, true);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 0, 1);
        g.addEdge(1, 2, 5);

        SCCFinder finder = new SCCFinder(new Metrics());
        SCCResult result = finder.findSCC(g);

        Graph dag = result.condensationGraph;
        // Expect DAG with 2 components: [0,1], [2]
        assertEquals(2, dag.getNodeCount());
        assertEquals(1, dag.getAllEdges().size());
    }
}
