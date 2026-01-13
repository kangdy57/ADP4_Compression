package de.hawhamburg.hamann.trees.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Führt die empirische Analyse für die Aufgabe 3.3 (Binary Search Tree) durch.
 * Berechnet das Arithmetische Mittel der durchschnittlichen Pfadlänge über 1.000 Läufe
 * und vergleicht es mit der theoretischen Funktion.
 */
public class BSTreeAnalysis {

    public static void main(String[] args) {
        // Fester Seed (42), um die Reproduzierbarkeit der Analyse zu gewährleisten.
        Random random = new Random(42);

        // Anzahl der Wiederholungen pro Schlüsselanzahl N
        int runsPerN = 1000;

        // Ausgabe des CSV-Headers in die Konsole
        System.out.println("n;avgDepthEmpirical;avgDepthTheory");

        // Schleife: n von 100 bis 10.000 in 100er-Schritten
        for (int n = 100; n <= 10000; n += 100) {
            double sumAvgDepth = 0.0;

            // Führe die Messung 1.000 Mal durch
            for (int run = 0; run < runsPerN; run++) {
                // Erzeuge für jeden Lauf einen neuen, leeren Baum
                BSTree<Integer, Integer> tree = new BSTree<>();

                // Erzeuge n verschiedene, eindeutige Schlüssel (0 bis n-1)
                List<Integer> keys = new ArrayList<>(n);
                for (int i = 0; i < n; i++) {
                    keys.add(i);
                }

                // Mische die Schlüssel zufällig (Simuliert einen Randomly Built BST)
                Collections.shuffle(keys, random);

                // Füge die gemischten Schlüssel in den Baum ein
                for (Integer key : keys) {
                    tree.insert(key, key);
                }

                // Berechne die Durchschnittliche Pfadlänge (APL)
                // Formel (Hinweis): APL = (Interne Pfadlänge / Größe des Baumes) + 1
                double avgDepth = (double) tree.getInternalPathLength() / tree.size() + 1.0;
                sumAvgDepth += avgDepth;
            }

            // Berechne das Arithmetische Mittel der 1.000 Messungen
            double meanAvgDepth = sumAvgDepth / runsPerN;

            // Berechne den Theoriewert: 1.39 * log2(n) - 1.85
            // log2(n) = Math.log(n) / Math.log(2)
            double theory = 1.39 * (Math.log(n) / Math.log(2)) - 1.85;

            // Ausgabe der Messwerte im CSV-Format (mit 6 Nachkommastellen)
            System.out.printf("%d;%.6f;%.6f%n", n, meanAvgDepth, theory);

            // Fortschrittsanzeige (optional)
            if (n % 1000 == 0) {
                System.err.printf("Progress: %d of 10000 processed.%n", n);
            }
        }
    }
}