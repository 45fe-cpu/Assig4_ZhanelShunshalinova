package graph.domain;

import java.util.List;

/**
 * Represents the result of a path computation.
 * Immutable DTO for use cases.
 */
public class PathResult {

    public final int[] distances;
    public final int[] predecessors;
    public final List<Integer> criticalPath;
    public final int criticalPathLength;
    public final long timeNs;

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
