package graph.usecase;

import graph.common.Metrics;
import graph.domain.Graph;

import org.junit.Test;
import java.util.*;

import static org.junit.Assert.*;

public class TopologicalSorterTest {

    @Test
    public void testSimpleTopoSort() {
        Graph g = new Graph(4, true);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);
        g.addEdge(2, 3, 1);

        TopologicalSorter sorter = new TopologicalSorter(new Metrics());
        List<Integer> order = sorter.topologicalSort(g);

        assertEquals(4, order.size());
        assertTrue(order.indexOf(0) < order.indexOf(1));
        assertTrue(order.indexOf(1) < order.indexOf(2));
        assertTrue(order.indexOf(2) < order.indexOf(3));
    }

    @Test
    public void testMultipleSources() {
        Graph g = new Graph(5, true);
        g.addEdge(0, 2, 1);
        g.addEdge(1, 2, 1);
        g.addEdge(2, 3, 1);
        g.addEdge(2, 4, 1);

        TopologicalSorter sorter = new TopologicalSorter(new Metrics());
        List<Integer> order = sorter.topologicalSort(g);

        // both 0 and 1 must appear before 2
        assertTrue(order.indexOf(0) < order.indexOf(2));
        assertTrue(order.indexOf(1) < order.indexOf(2));
    }
}
