package graph.domain;

import java.util.Objects;

/**
 * Represents a directed weighted edge in a graph.
 * Immutable value-object used across use cases.
 */
public class Edge {

    private final int from;
    private final int to;
    private final int weight;

    public Edge(int from, int to, int weight) {
        this.from = from;
        this.to = to;
        this.weight = weight;
    }

    public Edge(int from, int to) {
        this(from, to, 1);
    }

    public int getFrom() {
        return from;
    }

    public int getTo() {
        return to;
    }

    public int getWeight() {
        return weight;
    }

    @Override
    public String toString() {
        return from + " -> " + to + (weight != 1 ? " (" + weight + ")" : "");
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Edge)) return false;
        Edge other = (Edge) obj;
        return from == other.from && to == other.to && weight == other.weight;
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, to, weight);
    }
}
