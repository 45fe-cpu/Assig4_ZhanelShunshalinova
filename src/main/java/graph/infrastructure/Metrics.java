package graph.infrastructure;

public class Metrics {
    private long startTime;
    private int dfsVisits;
    private int edgeTraversals;
    private int queueOperations;

    public void startTimer() {
        startTime = System.nanoTime();
    }

    public long stopTimer() {
        return System.nanoTime() - startTime;
    }

    public void incrementDFSCount() { dfsVisits++; }
    public void incrementEdgeTraversals() { edgeTraversals++; }
    public void incrementQueueOperations() { queueOperations++; }

    public int getDfsVisits() { return dfsVisits; }
    public int getEdgeTraversals() { return edgeTraversals; }
    public int getQueueOperations() { return queueOperations; }

    public void reset() {
        dfsVisits = 0;
        edgeTraversals = 0;
        queueOperations = 0;
    }
}