package graph.common;

/**
 * Metrics tracker used to collect performance data
 * during graph algorithm execution.
 *
 * This class follows Clean Architecture principles:
 * - Pure domain logic (no external dependencies)
 * - Immutable timing logic except for increments
 * - Clear separation of responsibilities
 */
public class Metrics {

    private long startTime;

    private int relaxations;
    private int dfsVisits;
    private int queueOperations;
    private int edgeTraversals;

    /**
     * Starts the high-resolution timer for an algorithm run.
     */
    public void startTimer() {
        startTime = System.nanoTime();
    }

    /**
     * Stops the timer and returns the elapsed time in nanoseconds.
     * @return elapsed time in nanoseconds
     */
    public long stopTimer() {
        return System.nanoTime() - startTime;
    }

    /**
     * Records a relaxation step used in shortest/longest path algorithms.
     */
    public void incrementRelaxations() {
        relaxations++;
    }

    /**
     * Records traversal of an edge in any algorithm.
     */
    public void incrementEdgeTraversals() {
        edgeTraversals++;
    }

    /**
     * Records a DFS visit call (Tarjan / SCC).
     */
    public void incrementDFSCount() {
        dfsVisits++;
    }

    /**
     * Records queue operations (Topological Sort, BFS).
     */
    public void incrementQueueOperations() {
        queueOperations++;
    }


    // === Getters ===

    public int getRelaxations() {
        return relaxations;
    }

    public int getDfsVisits() {
        return dfsVisits;
    }

    public int getQueueOperations() {
        return queueOperations;
    }

    public int getEdgeTraversals() {
        return edgeTraversals;
    }

    /**
     * Fully resets all metrics counters to initial values.
     */
    public void reset() {
        relaxations = 0;
        dfsVisits = 0;
        queueOperations = 0;
        edgeTraversals = 0;
    }
}
