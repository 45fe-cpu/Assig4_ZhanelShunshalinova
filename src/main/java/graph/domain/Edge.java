package graph.domain;

import java.util.Objects;


public class Edge {
    private final int from;
    private final int to;
    private final int weight;

    // Конструктор для взвешенного графа
    public Edge(int from, int to, int weight) {
        this.from = from;
        this.to = to;
        this.weight = weight;
    }

    // Конструктор для невзвешенного графа
    public Edge(int from, int to) {
        this(from, to, 1);
    }

    // Геттеры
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
        if (obj == null || getClass() != obj.getClass()) return false;
        Edge edge = (Edge) obj;
        return from == edge.from && to == edge.to && weight == edge.weight;
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, to, weight);
    }
}