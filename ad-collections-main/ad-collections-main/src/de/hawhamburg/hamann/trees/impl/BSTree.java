package de.hawhamburg.hamann.trees.impl;

import de.hawhamburg.hamann.trees.BinarySearchTree;
import java.util.*;
import java.util.function.Consumer;

/**
 * Implementierung eines Binären Suchbaums (Binary Search Tree, BST).
 * Der Baum speichert Schlüssel-Wert-Paare (K, E) und hält die BST-Eigenschaft ein (linker Schlüssel < Wurzel < rechter Schlüssel).
 * @param <K> Der Schlüsseltyp, der Comparable sein muss (zur Sortierung).
 * @param <E> Der Elementtyp (die Nutzdaten).
 */
public class BSTree<K extends Comparable<K>, E> implements BinarySearchTree<K, E> {

    // --- Core Variables ---
    private BSTNode<K, E> head; // Die Wurzel (Root) des Baumes.
    private int size;           // Die aktuelle Anzahl der Knoten im Baum.
    private long internalPathLength = 0; // Metrik für die Summe der Tiefen aller Knoten (für Analyse/Aufgabe 3.3).

    // --- Inner Class (Node) ---
    /**
     * Repräsentiert einen einzelnen Knoten im BST.
     * Speichert das Schlüssel-Wert-Paar und die Referenzen zu den Kindern.
     */
    private static class BSTNode<NK extends Comparable<NK>, NE> {
        public NK key;      // Der Schlüssel, der die Sortierung bestimmt.
        public NE element;  // Die Nutzdaten.
        public BSTNode<NK, NE> left;  // Linkes Kind / Teilbaum.
        public BSTNode<NK, NE> right; // Rechtes Kind / Teilbaum.

        public BSTNode(NK key, NE e) {
            this.key = key;
            this.element = e;
            this.left = null;
            this.right = null;
        }
    }

    // --- 1. INSERTION (Recursive) ---
    @Override
    public void insert(K key, E e) {
        // Startet die rekursive Einfügung an der Wurzel (Tiefe 0).
        head = insertRecursive(head, key, e, 0);
    }

    /**
     * Rekursiver Hilfsalgorithmus zum Einfügen eines Knotens.
     * @param node Der aktuelle Knoten im rekursiven Abstieg.
     * @param depth Die Tiefe des Knotens im Baum (für die Pfadlängenberechnung).
     * @return Der aktualisierte Knoten (wichtig für die Neuzuweisung von Referenzen).
     */
    private BSTNode<K, E> insertRecursive(BSTNode<K, E> node, K key, E e, int depth) {
        // Basisfall: Leerer Platz gefunden. Erzeuge neuen Knoten.
        if (node == null) {
            size++; // Erhöhe die Knotenzahl.
            internalPathLength += depth; // Aktualisiere die interne Pfadlänge.
            return new BSTNode<>(key, e);
        }

        int cmp = key.compareTo(node.key); // Vergleich des neuen Schlüssels mit dem aktuellen Knotenschlüssel.

        if (cmp < 0) {
            // Schlüssel ist kleiner: Abstieg nach links.
            node.left = insertRecursive(node.left, key, e, depth + 1);
        } else if (cmp > 0) {
            // Schlüssel ist größer: Abstieg nach rechts.
            node.right = insertRecursive(node.right, key, e, depth + 1);
        } else {
            // Schlüssel ist gleich: Element existiert bereits. Daten überschreiben.
            node.element = e;
            // Die Größe und Pfadlänge ändern sich in diesem Fall nicht.
        }
        return node; // Rückgabe des unveränderten oder aktualisierten Knotens.
    }

    // --- 2. SEARCH (Recursive - Matches Lecture 'searchR') ---
    @Override
    public E get(K key) throws NoSuchElementException {
        E result = searchR(head, key);
        if (result == null) {
            // Schlüssel nicht gefunden (searchR hat null zurückgegeben).
            throw new NoSuchElementException("Key " + key + " not found.");
        }
        return result;
    }

    /**
     * Rekursiver Hilfsalgorithmus zur Suche im BST.
     * Nutzt die BST-Eigenschaft für effizienten Abstieg.
     */
    private E searchR(BSTNode<K, E> n, K key) {
        if (n == null) return null; // Basisfall: Ende des Baumes erreicht.

        int cmp = n.key.compareTo(key);

        if (cmp == 0) {
            return n.element; // Treffer: Schlüssel gefunden.
        } else if (cmp > 0) {
            return searchR(n.left, key); // Gesuchter Schlüssel ist kleiner, suche links.
        } else {
            return searchR(n.right, key); // Gesuchter Schlüssel ist größer, suche rechts.
        }
    }

    // --- 3. TRAVERSALS ---

    /**
     * Iterative Pre-Order (Tiefensuche - Wurzel -> Links -> Rechts) mit Stack.
     * Verarbeitet das Element sofort nach dem Entnehmen vom Stack.
     */
    public void traverseS(Consumer<E> visitor) {
        if (head == null) return;
        Stack<BSTNode<K, E>> s = new Stack<>();
        s.push(head);
        while (!s.isEmpty()) {
            BSTNode<K, E> h = s.pop();
            visitor.accept(h.element);

            // Rechtes Kind zuerst pushen (LIFO), damit Links als nächstes dran ist.
            if (h.right != null) s.push(h.right);
            if (h.left != null) s.push(h.left);
        }
    }

    /**
     * Iterative Level-Order (Breitensuche) mit Queue.
     * Verarbeitet alle Knoten einer Ebene, bevor zur nächsten Ebene gewechselt wird.
     */
    public void traverseQ(Consumer<E> visitor) {
        if (head == null) return;
        Queue<BSTNode<K, E>> q = new LinkedList<>(); // Queue für Breitensuche
        q.add(head);
        while (!q.isEmpty()) {
            BSTNode<K, E> h = q.remove(); // Knoten entnehmen (FIFO)
            visitor.accept(h.element);

            // Kinder hinzufügen (Reihenfolge ist hier unwichtig, solange sie vor der Verarbeitung kommen)
            if (h.left != null) q.add(h.left);
            if (h.right != null) q.add(h.right);
        }
    }

    /**
     * Rekursive In-Order (Links -> Wurzel -> Rechts).
     * Ruft den rekursiven Helfer auf, um die Knoten in sortierter Reihenfolge zu besuchen.
     */
    public void visit(Consumer<E> visitor) {
        visitR(head, visitor);
    }

    /**
     * Rekursiver Helfer für die In-Order Traversierung.
     */
    private void visitR(BSTNode<K, E> n, Consumer<E> visitor) {
        if (n == null) return; // Basisfall

        visitR(n.left, visitor);      // 1. Links (Abstieg)
        visitor.accept(n.element);    // 2. Wurzel (Visit)
        visitR(n.right, visitor);     // 3. Rechts (Abstieg)
    }

    // --- 4. REMOVAL (Standard) ---
    @Override
    public void remove(K key) throws NoSuchElementException {
        int sizePre = size;
        // Startet die rekursive Löschung.
        head = removeRecursive(head, key);

        // Prüft, ob die Größe nach der Rekursion tatsächlich abgenommen hat.
        if (sizePre == size) {
            throw new NoSuchElementException("Key " + key + " not found.");
        }
    }

    /**
     * Rekursiver Hilfsalgorithmus zum Löschen eines Knotens.
     * Behandelt alle drei Löschfälle eines BST.
     */
    private BSTNode<K, E> removeRecursive(BSTNode<K, E> node, K key) {
        if (node == null) return null; // Basisfall: Schlüssel nicht gefunden.

        int cmp = key.compareTo(node.key);

        if (cmp < 0) {
            // Schlüssel ist kleiner: weiter links suchen.
            node.left = removeRecursive(node.left, key);
        } else if (cmp > 0) {
            // Schlüssel ist größer: weiter rechts suchen.
            node.right = removeRecursive(node.right, key);
        } else {
            // Schlüssel gefunden (cmp == 0). Löschung behandeln.

            // Fall 1: Knoten hat 0 oder 1 Kind (links).
            if (node.left == null) {
                size--; // Größe reduzieren, da der Knoten entfernt wird.
                return node.right; // Knoten wird durch rechtes Kind ersetzt (oder null).
            }
            // Fall 2: Knoten hat 0 oder 1 Kind (rechts).
            if (node.right == null) {
                size--; // Größe reduzieren.
                return node.left; // Knoten wird durch linkes Kind ersetzt.
            }

            // Fall 3: Knoten hat ZWEI Kinder.
            // Finde den Inorder-Successor (den kleinsten Knoten im rechten Teilbaum).
            BSTNode<K, E> successor = findMin(node.right);

            // Überschreibe die Daten des zu löschenden Knotens mit denen des Successors.
            node.key = successor.key;
            node.element = successor.element;

            // Lösche den *ursprünglichen* Successor-Knoten (der jetzt an anderer Stelle kopiert wurde)
            // im rechten Teilbaum (er hat höchstens ein rechtes Kind, daher ist dieser Aufruf einfach).
            node.right = removeRecursive(node.right, successor.key);
        }
        return node;
    }

    /**
     * Hilfsmethode: Findet den Knoten mit dem kleinsten Schlüssel im gegebenen Teilbaum.
     * Dies ist der Inorder-Successor, indem man immer nach links absteigt.
     */
    private BSTNode<K, E> findMin(BSTNode<K, E> node) {
        while (node.left != null) node = node.left;
        return node;
    }

    // --- 5. UTILS ---

    @Override
    public boolean contains(K key) {
        // Nutzt die bestehende rekursive Suchfunktion.
        return searchR(head, key) != null;
    }

    @Override
    public int size() {
        return size;
    }

    /**
     * Gibt die Metrik für die Summe der Tiefen aller Knoten zurück (für Analyse).
     * Wird in insertRecursive aktualisiert.
     */
    public long getInternalPathLength() {
        return internalPathLength;
    }

    /**
     * Setzt den gesamten Baum zurück auf den Anfangszustand.
     */
    public void reset() {
        head = null;
        size = 0;
        internalPathLength = 0;
    }

    // --- 6. TO STRING (Visualisierungshilfe) ---
    // Diese Sektion ist optimiert, um den Baum in Reverse In-Order auszugeben,
    // was zu einer horizontalen, leicht lesbaren Baumdarstellung führt.

    @Override
    public String toString() {
        final StringBuffer sb = new StringBuffer("BinaryST\n");
        toStringR(sb, head, 0);
        return sb.toString();
    }

    private void toStringR(StringBuffer sb, BSTNode<K, E> node, int h) {
        if (node == null) {
            printNode(sb, null, h);
            return;
        }
        toStringR(sb, node.right, h + 1); // Zuerst Rechts (damit der Baum nach oben/rechts wächst)
        printNode(sb, node.element, h);   // Wurzel (Ausgabe)
        toStringR(sb, node.left, h + 1);  // Dann Links
    }

    private void printNode(StringBuffer sb, E item, int h) {
        // Fügt Einrückungen entsprechend der Tiefe (h) hinzu
        sb.append("  ".repeat(Math.max(0, h)));
        sb.append("[");
        sb.append(item == null ? "{null}" : item.toString());
        sb.append("]\n");
    }
}