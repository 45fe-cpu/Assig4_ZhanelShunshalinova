package graph.domain;

import java.util.List;

public class PathResult {
    public final int[] distances;
    public final int[] predecessors;
    public final List<Integer> criticalPath;
    public final int criticalPathLength;
    public final long timeNs; // optional metric

    public PathResult(int[] distances,
                      int[] predecessors,
                      List<Integer> criticalPath,
                      int criticalPathLength,
                      long timeNs) {

        this.distances = distances;
        this.predecessors = predecessors;
        this.criticalPath = criticalPath;
        this.criticalPathLength = criticalPathLength;
        this.timeNs = timeNs;
    }
}
