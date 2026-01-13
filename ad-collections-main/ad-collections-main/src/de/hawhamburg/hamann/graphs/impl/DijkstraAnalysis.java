package de.hawhamburg.hamann.graphs.impl;

import de.hawhamburg.hamann.graphs.Graph;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;

/**
 * Führt die empirische Analyse zur Laufzeit des Dijkstra-Algorithmus (Aufgabe 3.4) durch.
 * Misst die durchschnittliche Ausführungszeit in Nanosekunden (ns) in Abhängigkeit
 * von der Anzahl der Knoten (V) und Kanten (E).
 */
public class DijkstraAnalysis {

    public static void main(String[] args) {
        String fileName = "dijkstra_analysis_test.csv";
        System.out.println("Starte die gemittelte Dijkstra-Analyse...");

        // Initialisiert eine (unbenutzte) Graphen-Instanz, der eigentliche Graph wird in runDijkstraTrial neu erstellt.
        Graph<Integer> graph = new GraphImpl<>();
        Random rand = new Random();

        // --- Konfiguration für die Mittelwertbildung ---
        final int REPETITIONS = 50; // Anzahl der Messwiederholungen pro N-Wert

        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            // Schreibe den CSV-Header
            writer.println("Nodes;Edges;Average_Time_ns");

            // Äußere Schleife: Analysiere Graphen von V=100 bis V=2000 in 100er-Schritten
            for (int v = 100; v <= 2000; v += 100) {

                long totalDuration = 0;
                // Definiert die Kantendichte (hier ein Sparse Graph: E = 5 * V)
                int edgeCount = v * 5;

                // --- 1. Warm-up und JIT-Stabilisierung (Durchläufe ohne Zeitmessung) ---
                // Wichtig, damit der Just-In-Time Compiler den Code optimieren kann.
                for (int w = 0; w < 10; w++) {
                    runDijkstraTrial(graph, v, rand);
                }

                // --- 2. Messschleife ---
                for (int i = 0; i < REPETITIONS; i++) {
                    long duration = runDijkstraTrial(graph, v, rand);
                    totalDuration += duration;
                }

                // Berechnet das arithmetische Mittel der Messungen
                long averageDuration = totalDuration / REPETITIONS;

                // Schreibe das Ergebnis in die CSV-Datei
                writer.printf("%d;%d;%d%n", v, edgeCount, averageDuration);
                System.out.println("Verarbeitet V=" + v + ", Durchschnittszeit=" + averageDuration + " ns");
            }

            System.out.println("\nAnalyse abgeschlossen. Ergebnisse gespeichert in " + fileName);

        } catch (IOException e) {
            System.err.println("Ein Fehler ist aufgetreten: " + e.getMessage());
        }
    }

    /**
     * Hilfsmethode, um einen Graphen der Größe V zu generieren und die Laufzeit
     * des Dijkstra-Algorithmus zu messen.
     * Gibt die Laufzeit in Nanosekunden zurück.
     */
    private static long runDijkstraTrial(Graph<Integer> graph, int v, Random rand) {
        // Erzeugt eine NEUE Graphen-Instanz für jeden Testlauf.
        // Dies ersetzt eine fehlende "reset()" Methode und garantiert einen sauberen Start.
        Graph<Integer> trialGraph = new GraphImpl<>();

        // Fügt Knoten (Vertices) von 0 bis V-1 hinzu
        for (int i = 0; i < v; i++) {
            trialGraph.addVertex(i);
        }

        // Fügt zufällige Kanten hinzu
        int edgeCount = v * 5;
        for (int i = 0; i < edgeCount; i++) {
            // Wählt zufällige Start- und Zielknoten
            int source = rand.nextInt(v);
            int target = rand.nextInt(v);
            // Wählt ein zufälliges Gewicht (1 bis 100)
            int weight = rand.nextInt(100) + 1;
            trialGraph.addEdge(source, target, weight);
        }

        // Wählt zufälligen Start- und Endknoten für Dijkstra
        int startNode = rand.nextInt(v);
        int endNode = rand.nextInt(v);

        // --- Zeitmessung ---
        long startTime = System.nanoTime();
        trialGraph.shortestPathDijkstra(startNode, endNode);
        long endTime = System.nanoTime();

        return endTime - startTime;
    }
}