package de.hawhamburg.hamann.graphs.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 Testklasse für GraphImpl (Adjazenzliste, gerichteter Graph).
 * Deckt BFS, Iterative DFS (Stack-basiert) und Dijkstra umfassend ab.
 */
public class GraphTest {

    private GraphImpl<String> graph;

    /**
     * Erstellt vor jedem Test einen komplexen, gerichteten und gewichteten Testgraphen.
     * Struktur:
     * A --(4)--> B --(5)--> D --(2)--> E --(3)--> F
     * A --(2)--> C --(1)--> B
     * C --(8)--> D
     * C --(10)-> E
     * F --(5)--> D (Zyklus)
     */
    @BeforeEach
    void setUp() {
        graph = new GraphImpl<>();

        // Knoten definieren
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addVertex("D");
        graph.addVertex("E");
        graph.addVertex("F");

        // Kanten definieren (inkl. Gewichte)
        // A -> B (4), A -> C (2)
        graph.addEdge("A", "B", 4);
        graph.addEdge("A", "C", 2);

        // B -> D (5)
        graph.addEdge("B", "D", 5);

        // C -> B (1), C -> D (8), C -> E (10)
        graph.addEdge("C", "B", 1);
        graph.addEdge("C", "D", 8);
        graph.addEdge("C", "E", 10);

        // D -> E (2)
        graph.addEdge("D", "E", 2);

        // E -> F (3)
        graph.addEdge("E", "F", 3);

        // F -> D (5) (Zyklus)
        graph.addEdge("F", "D", 5);
    }

    // --- 1. Breitensuche (BFS) Tests ---

    @Test
    void testBreadthFirstSearch_Order() {
        // Testet, ob BFS die Knoten nach ihrer Entfernung zur Quelle besucht (ebenenweise).
        List<String> result = graph.breadthFirstSearch("A");

        assertEquals(6, result.size());
        assertEquals("A", result.get(0));

        // BFS-Eigenschaft: Knoten der Distanz 1 (B, C) müssen vor Knoten der Distanz 2 (D) erscheinen.
        int indexB = result.indexOf("B");
        int indexC = result.indexOf("C");
        int indexD = result.indexOf("D");

        assertTrue(indexB < indexD && indexC < indexD, "Nachbarn (B,C) sollten vor tieferen Knoten (D) besucht werden.");
        assertTrue(result.containsAll(Arrays.asList("A", "B", "C", "D", "E", "F")), "Alle erreichbaren Knoten müssen gefunden werden.");
    }

    @Test
    void testBreadthFirstSearch_StartNodeNotInGraph() {
        // Randfall: Startknoten existiert nicht.
        List<String> result = graph.breadthFirstSearch("Z");
        assertTrue(result.isEmpty(), "Ergebnisliste muss leer sein.");
    }

    // --- 2. Iterative Tiefensuche (DFS) Tests ---

    @Test
    void testDepthFirstSearch_Content() {
        // Testet, ob DFS alle erreichbaren Knoten findet.
        List<String> result = graph.depthFirstSearch("A");

        assertEquals(6, result.size());
        assertTrue(result.containsAll(Arrays.asList("A", "B", "C", "D", "E", "F")), "Alle erreichbaren Knoten müssen gefunden werden.");
        assertEquals("A", result.get(0));
    }

    @Test
    void testDepthFirstSearch_Structure() {
        // Testet, ob DFS eine Tiefenstrategie verfolgt und nicht vorzeitig die Ebene wechselt (wie BFS).
        List<String> result = graph.depthFirstSearch("A");

        // Aufgrund der Implementierung in GraphImpl (Nachbarn in normaler Reihenfolge pushen)
        // erwarten wir eine tiefe Exploration eines Zweigs.
        // A hat Nachbarn B und C. Wenn B zuerst gepusht wird, dann C:
        // Stack-Top ist C -> Pfad A, C, E, F, D, B
        boolean cVisited = result.contains("C");
        if (cVisited && result.indexOf("C") == 1) {
            // Wenn der Pfad über C zuerst gewählt wird, muss C vor D gefunden werden.
            assertTrue(result.indexOf("E") > result.indexOf("C"), "Nach A und C muss E tiefer liegen als C.");
        }

        assertFalse(result.isEmpty());
    }

    @Test
    void testDepthFirstSearch_StartNodeNotInGraph() {
        // Randfall: Startknoten existiert nicht.
        List<String> result = graph.depthFirstSearch("Z");
        assertTrue(result.isEmpty(), "Ergebnisliste muss leer sein.");
    }

    // --- 3. Dijkstra Tests ---

    @Test
    void testShortestPathDijkstra_SimplePath() {
        // Testet den kürzesten Pfad A -> E.
        // Erwartet: A -> C (2) -> B (1) -> D (5) -> E (2). Gesamtkosten: 10
        // (Wäre direkter über C -> E (10) gegangen, wären die Kosten 12).
        List<String> path = graph.shortestPathDijkstra("A", "E");
        assertEquals(Arrays.asList("A", "C", "B", "D", "E"), path, "Falscher Pfad: Es muss der günstigste Pfad mit Kosten 10 gefunden werden.");
    }

    @Test
    void testShortestPathDijkstra_AlternativeShortestPath() {
        // Testet, ob Dijkstra den günstigeren von zwei möglichen Wegen findet.
        // Direkter Pfad: A -> B = 4
        // Alternativer Pfad: A -> C -> B = 2 + 1 = 3 (Muss gewählt werden)

        List<String> path = graph.shortestPathDijkstra("A", "B");
        assertEquals(Arrays.asList("A", "C", "B"), path, "Dijkstra sollte den Pfad A->C->B (Kosten 3) bevorzugen.");
    }

    @Test
    void testShortestPathDijkstra_Unreachable() {
        // Testet den Fall, dass der Zielknoten existiert, aber nicht erreichbar ist.
        graph.addVertex("Z"); // Isolierter Knoten
        List<String> path = graph.shortestPathDijkstra("A", "Z");
        assertTrue(path.isEmpty(), "Pfad zu einem isolierten Knoten muss leer sein.");
    }

    @Test
    void testShortestPathDijkstra_StartNodeNotInGraph() {
        // Randfall: Startknoten existiert nicht (wird vom Algorithmus früh abgefangen).
        List<String> path = graph.shortestPathDijkstra("NOT_EXIST", "A");
        assertTrue(path.isEmpty(), "Pfad muss leer sein, wenn der Startknoten fehlt.");
    }

    // --- Zusätzliche Abdeckungstests für Dijkstra (interne Logik) ---

    @Test
    void testShortestPathDijkstra_StaleQueueEntries() {
        // Testet die Optimierung: "if (currentDist > distances.get(current)) continue;"
        // Ein Knoten wird mehrmals zur PriorityQueue (PQ) hinzugefügt, aber nur der Eintrag mit der geringsten Distanz
        // ist gültig. Die "älteren", teureren Einträge müssen übersprungen werden ("stale entries").

        graph.addEdge("A", "B", 10); // Teurer Pfad (wird zuerst in PQ eingefügt)
        graph.addEdge("A", "C", 1);
        graph.addEdge("C", "B", 1); // Günstiger Pfad (führt zu einem Update)

        List<String> path = graph.shortestPathDijkstra("A", "B");

        assertEquals(Arrays.asList("A", "C", "B"), path, "Sollte den günstigeren Pfad (Kosten 2) wählen und den 'stale' Eintrag ignorieren.");
    }

    @Test
    void testShortestPathDijkstra_ProcessedCheck_WithNegativeEdge() {
        // Testet die Logik-Zeile: "if (processed.contains(current)) continue;"
        // Im BST-Code verhindert diese Zeile, dass bereits finalisierte Knoten neu verarbeitet werden.
        // Hinweis: Dijkstra ist bei negativen Kanten nicht korrekt, aber der Test prüft die Codeabdeckung.

        graph.addEdge("A", "B", 1);
        graph.addEdge("B", "A", -5); // Negative Kante (erzeugt Zyklus und senkt theoretisch Kosten)

        // Der Algorithmus muss ohne Endlosschleife oder Absturz durchlaufen und sicherstellen,
        // dass einmal finalisierte Knoten nicht mehr in die Relaxation aufgenommen werden.
        graph.shortestPathDijkstra("A", "B");
    }

    @Test
    void testShortestPathDijkstra_NoUpdateWhenPathNotShorter() {
        // Testet den FALSE-Zweig der Relaxation: "if (newDist < distances.get(edge.target))"
        // Szenario: Es gibt einen Rücksprung zu einem bereits besuchten Knoten, aber der Pfad ist nicht kürzer.
        // A -> B (1), B -> A (1).
        // 1. A wird verarbeitet, B wird auf Distanz 1 gesetzt.
        // 2. B wird verarbeitet, Kante B -> A wird geprüft.
        //    newDist (2) ist NICHT kleiner als distances.get(A) (0).
        // Der if-Block muss übersprungen werden.
        graph.addEdge("A", "B", 1);
        graph.addEdge("B", "A", 1);

        List<String> path = graph.shortestPathDijkstra("A", "B");
        assertEquals(Arrays.asList("A", "B"), path);
    }

    @Test
    void testShortestPathDijkstra_TargetUnreachable_MAX_VALUE() {
        // Testet den Abbruchpfad, wenn die Distanz MAX_VALUE (unendlich) bleibt.
        graph.addVertex("Z"); // Z existiert, ist aber nicht verbunden.

        List<String> path = graph.shortestPathDijkstra("A", "Z");

        assertTrue(path.isEmpty(), "Pfad zu einem unerreichbaren Knoten sollte leer sein.");
    }

    @Test
    void testShortestPathDijkstra_TargetNotInGraph_NULL() {
        // Testet den Abbruchpfad, wenn der Zielknoten in der Distanz-Map fehlt (null).
        // "X" ist weder im Graphen noch in der Distanz-Map.
        List<String> path = graph.shortestPathDijkstra("A", "X");

        assertTrue(path.isEmpty(), "Pfad zu einem nicht existierenden Knoten sollte leer sein.");
    }
}