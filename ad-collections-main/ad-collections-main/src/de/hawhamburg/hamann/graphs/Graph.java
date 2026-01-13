package de.hawhamburg.hamann.graphs;

import java.util.List;

/**
 * A generic Graph interface supporting weighted edges.
 *
 * @param <T> The type of the vertex ID (e.g., String, Integer).
 */
public interface Graph<T> {

    /** Adds a vertex to the graph. */
    void addVertex(T vertex);

    /** Adds a weighted, directed edge between source and destination. */
    void addEdge(T source, T destination, int weight);

    /** Performs Depth-First Search (Tiefensuche) starting at the given node. */
    List<T> depthFirstSearch(T start);

    /** Performs Breadth-First Search (Breitensuche) starting at the given node. */
    List<T> breadthFirstSearch(T start);

    /**
     * Calculates the shortest path from start to end using Dijkstra's algorithm.
     * @return A list of vertices representing the path (e.g., [Start, A, B, End]).
     */
    List<T> shortestPathDijkstra(T start, T end);
}