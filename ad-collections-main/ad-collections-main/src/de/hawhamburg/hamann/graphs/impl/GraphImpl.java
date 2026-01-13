package de.hawhamburg.hamann.graphs.impl;

import de.hawhamburg.hamann.graphs.Graph;

import java.util.*;

/**
 * Implementierung eines gerichteten, gewichteten Graphen unter Verwendung einer Adjazenzliste.
 * Implementiert die Algorithmen DFS (iterativ), BFS und Dijkstra.
 *
 * @param <T> Der Typ der Knotendaten (z.B. Integer, String)
 */
public class GraphImpl<T> implements Graph<T> {

    // Adjazenzliste: Ordnet jeden Knoten einer Liste seiner ausgehenden Kanten zu.
    private final Map<T, List<Edge<T>>> adjacencyList = new HashMap<>();

    // --- Innere Klasse für Kanten (Edges) ---
    /**
     * Repräsentiert eine gerichtete, gewichtete Kante.
     */
    private static class Edge<T> {
        T target;   // Zielknoten der Kante
        int weight; // Gewicht der Kante (Kosten)

        public Edge(T target, int weight) {
            this.target = target;
            this.weight = weight;
        }
    }

    @Override
    public void addVertex(T vertex) {
        // Fügt einen neuen Knoten hinzu, falls er noch nicht existiert.
        // Die Liste der ausgehenden Kanten wird initial leer erstellt.
        adjacencyList.putIfAbsent(vertex, new ArrayList<>());
    }

    @Override
    public void addEdge(T source, T destination, int weight) {
        // Stellt sicher, dass Start- und Zielknoten existieren.
        addVertex(source);
        addVertex(destination);
        // Fügt die neue Kante zur Adjazenzliste des Startknotens hinzu.
        adjacencyList.get(source).add(new Edge<>(destination, weight));
    }

    // --- 1. TIEFENSUCHE (Depth-First Search, DFS) - Iterativ ---
    // DFS nutzt einen Stack (LIFO-Prinzip).

    @Override
    public List<T> depthFirstSearch(T start) {
        List<T> visitedOrder = new ArrayList<>();

        // Prüft, ob der Startknoten überhaupt im Graphen existiert.
        if (!adjacencyList.containsKey(start)) return visitedOrder;

        // Datenstruktur: Stack (Deque wird als Stack genutzt, da effizienter als java.util.Stack)
        Deque<T> stack = new ArrayDeque<>();
        Set<T> visited = new HashSet<>(); // Set zur Speicherung besuchter Knoten

        // Initialisierung: Starte an der Wurzel.
        stack.push(start);

        // Schleife läuft, solange es noch Knoten zu besuchen gibt.
        while (!stack.isEmpty()) {
            // 1. Entnimm den obersten Knoten vom Stack (LIFO).
            T current = stack.pop();

            // 2. Verarbeite den Knoten, falls er noch nicht besucht wurde.
            // (Diese Prüfung verhindert, dass derselbe Knoten mehrfach verarbeitet wird.)
            if (!visited.contains(current)) {
                visited.add(current);
                visitedOrder.add(current); // Besuchsreihenfolge speichern.

                // 3. Füge die Nachbarn zum Stack hinzu.
                List<Edge<T>> neighbors = adjacencyList.get(current);

                // Durchlaufe die Nachbarn und füge sie dem Stack hinzu, falls unbesucht.
                // Achtung: Die Reihenfolge des Pushs (hier: in normaler Iterationsreihenfolge)
                // beeinflusst die genaue Besuchsreihenfolge bei mehreren Nachbarn.
                for (Edge<T> edge : neighbors) {
                    if (!visited.contains(edge.target)) {
                        stack.push(edge.target);
                    }
                }
            }
        }

        return visitedOrder;
    }

    // --- 2. BREITENSUCHE (Breadth-First Search, BFS) ---
    // BFS nutzt eine Queue (FIFO-Prinzip).

    @Override
    public List<T> breadthFirstSearch(T start) {
        List<T> visitedOrder = new ArrayList<>();
        if (!adjacencyList.containsKey(start)) return visitedOrder;

        Set<T> visited = new HashSet<>();
        // Datenstruktur: Queue (Warteschlange)
        Queue<T> queue = new LinkedList<>();

        // Initialisierung
        visited.add(start);
        queue.add(start);

        // Schleife läuft, solange es noch Knoten zu besuchen gibt.
        while (!queue.isEmpty()) {
            // 1. Entnimm den vordersten Knoten aus der Queue (FIFO).
            T current = queue.poll();
            visitedOrder.add(current); // Verarbeite (besuche) den Knoten.

            // 2. Füge alle unbesuchten Nachbarn zur Queue hinzu.
            for (Edge<T> edge : adjacencyList.get(current)) {
                if (!visited.contains(edge.target)) {
                    visited.add(edge.target);
                    queue.add(edge.target);
                }
            }
        }

        return visitedOrder;
    }

    // --- 3. DIJKSTRA'S ALGORITHMUS (Kürzeste Pfade) ---
    // Dijkstra nutzt eine Priority Queue, um immer den Knoten mit der geringsten Distanz
    // zuerst zu verarbeiten.

    @Override
    public List<T> shortestPathDijkstra(T start, T end) {
        // Speichert die aktuell kürzeste Distanz vom Startknoten zu jedem anderen Knoten.
        Map<T, Integer> distances = new HashMap<>();
        // Speichert den Vorgänger-Knoten auf dem kürzesten Pfad.
        Map<T, T> previous = new HashMap<>();

        // PriorityQueue (Min-Heap): Sortiert nach der Distanz (dem Wert des Eintrags).
        PriorityQueue<AbstractMap.SimpleEntry<T, Integer>> pq = new PriorityQueue<>(
                Comparator.comparingInt(AbstractMap.SimpleEntry::getValue)
        );

        // Initialisierung der Distanzen: Alle auf unendlich, außer der Startknoten.
        for (T vertex : adjacencyList.keySet()) {
            distances.put(vertex, Integer.MAX_VALUE);
        }

        if (!distances.containsKey(start)) return new ArrayList<>(); // Startknoten existiert nicht

        distances.put(start, 0); // Distanz zum Startknoten ist 0.
        pq.add(new AbstractMap.SimpleEntry<>(start, 0));
        Set<T> processed = new HashSet<>(); // Menge der bereits finalisierten Knoten

        // Hauptschleife des Dijkstra-Algorithmus
        while (!pq.isEmpty()) {
            // Entnehme den Knoten mit der kleinsten Distanz.
            AbstractMap.SimpleEntry<T, Integer> currentEntry = pq.poll();
            T current = currentEntry.getKey();
            int currentDist = currentEntry.getValue();

            // Optimierungen: Ignoriere veraltete Einträge oder bereits finalisierte Knoten.
            if (currentDist > distances.get(current)) continue;
            if (processed.contains(current)) continue;

            processed.add(current); // Knoten ist finalisiert.

            if (current.equals(end)) break; // Zielknoten erreicht, Abbruch möglich.

            // Relaxation: Überprüfe alle Nachbarn (Kanten) des aktuellen Knotens.
            for (Edge<T> edge : adjacencyList.get(current)) {
                if (processed.contains(edge.target)) continue; // Zielknoten bereits finalisiert.

                // Berechne die neue Distanz über den aktuellen Knoten.
                int newDist = distances.get(current) + edge.weight;

                // Relaxation: Wenn die neue Distanz kürzer ist als die bisher bekannte Distanz...
                if (newDist < distances.get(edge.target)) {
                    // Aktualisiere die Distanz und den Vorgänger.
                    distances.put(edge.target, newDist);
                    previous.put(edge.target, current);
                    // Füge den aktualisierten Eintrag zur Priority Queue hinzu.
                    pq.add(new AbstractMap.SimpleEntry<>(edge.target, newDist));
                }
            }
        }

        // --- Pfadrekonstruktion ---
        List<T> path = new ArrayList<>();
        // Prüfe, ob der Zielknoten erreichbar war (Distanz ist nicht unendlich oder null).
        if (distances.get(end) == null || distances.get(end) == Integer.MAX_VALUE) return path;

        // Gehe vom Endknoten rückwärts über die Vorgänger-Map bis zum Startknoten.
        T step = end;
        while (step != null) {
            path.add(step);
            step = previous.get(step);
        }
        // Der Pfad ist aktuell rückwärts, muss umgedreht werden.
        Collections.reverse(path);
        return path;
    }
}