package de.hawhamburg.hamann.trees.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Umfassende JUnit 5 Tests für BSTree (Binärer Suchbaum), entwickelt,
 * um eine maximale Codeabdeckung der BST-Logik und der iterativen/rekursiven Algorithmen zu gewährleisten.
 */
public class BSTreeTest {

    // Der zu testende BST, verwendet Integer als Schlüssel (K) und String als Element (E).
    private BSTree<Integer, String> bst;

    @BeforeEach
    void setUp() {
        // Wird vor jedem Testfall ausgeführt: Erzeugt einen leeren BST.
        bst = new BSTree<>();
    }

    // --- Tests zur Kernfunktionalität des BST (Integer-Schlüssel) ---

    @Test
    void testInsertAndSize_Integer() {
        assertEquals(0, bst.size(), "Initial size must be 0.");

        // Einfügen der Wurzel (Tiefe 0)
        bst.insert(10, "Ten");
        assertEquals(1, bst.size());
        assertTrue(bst.contains(10), "Root key must be present.");
        assertEquals(0, bst.getInternalPathLength(), "IPL for 1 node (depth 0) must be 0.");

        // Einfügen von linkem (5) und rechtem (15) Kind (Tiefe 1)
        bst.insert(5, "Five");
        bst.insert(15, "Fifteen");
        assertEquals(3, bst.size());
        // 0 (Wurzel) + 1 (Links) + 1 (Rechts) = 2
        assertEquals(2, bst.getInternalPathLength(), "IPL for 3 nodes must be 2.");
    }

    @Test
    void testOverwriteElement_NewValueIsReturned() {
        // Testet den Fall, wenn ein Schlüssel (cmp == 0 in insertRecursive) bereits existiert.
        bst.insert(10, "Original Value");
        assertEquals("Original Value", bst.get(10));
        assertEquals(1, bst.size());

        // **Überschreiben** des Elements für denselben Schlüssel.
        bst.insert(10, "Overwritten Value");
        assertEquals("Overwritten Value", bst.get(10), "Element must be updated/overwritten.");
        assertEquals(1, bst.size(), "Size must not change during overwrite.");
    }

    @Test
    void testGet_SuccessAndFailure() {
        bst.insert(10, "Root");
        bst.insert(5, "Left");

        // Testet erfolgreiche Suche
        assertEquals("Root", bst.get(10));
        assertEquals("Left", bst.get(5));

        // Testet den Fehlerfall: Schlüssel nicht gefunden (getNode gibt null zurück)
        assertThrows(NoSuchElementException.class, () -> bst.get(99), "Searching non-existent key must throw exception.");

        // Testet contains() im Fehlerfall
        assertFalse(bst.contains(99));
    }

    // --- Tests zur Löschfunktion (Abdeckung aller 3 Fälle und Randfälle) ---

    @Test
    void testRemoveLeaf() {
        // Fall 1a: Löschen eines Blattknotens (Knoten ohne Kinder)
        bst.insert(10, "A");
        bst.insert(5, "B"); // 5 ist ein Blatt

        bst.remove(5);
        assertEquals(1, bst.size());
        assertFalse(bst.contains(5), "Leaf node 5 must be removed.");
    }

    @Test
    void testRemoveNodeWithOnlyLeftChild() {
        // Fall 1b: Löschen eines Knotens mit nur einem linken Kind.
        // Triggert: if (node.right == null) return node.left
        bst.insert(10, "A");
        bst.insert(5, "B"); // To Remove
        bst.insert(3, "C"); // Linkes Kind von 5

        bst.remove(5); // Entferne B
        assertEquals(2, bst.size());

        // Prüfung: Das Kind (3) muss an die Stelle des gelöschten Knotens (5) gerückt sein.
        assertFalse(bst.contains(5), "Node 5 must be gone.");
        assertTrue(bst.contains(3), "Child node 3 must still be present.");
    }

    @Test
    void testRemoveNodeWithOnlyRightChild() {
        // Fall 1c: Löschen eines Knotens mit nur einem rechten Kind.
        // Triggert: if (node.left == null) return node.right
        bst.insert(10, "A");
        bst.insert(5, "B"); // To Remove
        bst.insert(7, "C"); // Rechtes Kind von 5

        bst.remove(5); // Entferne B
        assertEquals(2, bst.size());
        assertEquals("C", bst.get(7), "Child node 7 must be the new successor of 10.");
        assertFalse(bst.contains(5));
    }

    @Test
    void testRemoveRootWithOneChild() {
        // Testet das Löschen der Wurzel, wenn diese nur ein Kind hat (Spezialfall von Fall 1).
        bst.insert(10, "Root");
        bst.insert(15, "Right");

        bst.remove(10);
        assertEquals(1, bst.size());
        assertEquals("Right", bst.get(15), "The child node 15 must be the new root.");
    }

    @Test
    void testRemoveNodeWithTwoChildren() {
        // Fall 2: Löschen mit zwei Kindern, wobei der Nachfolger (Successor) direkt das rechte Kind ist.
        // Baum: 10(R), 5(Remove), 3, 7(Successor)
        bst.insert(10, "Root");
        bst.insert(5, "To Remove");
        bst.insert(3, "Left");
        bst.insert(7, "Successor");

        bst.remove(5); // Entferne 5

        assertEquals(3, bst.size());
        assertFalse(bst.contains(5));
        // Prüft, ob 7 die Daten von 5 übernommen hat und jetzt der linke Knoten von 10 ist.
        assertEquals("Successor", bst.get(7), "Successor 7 must have moved to the position of 5.");
    }

    @Test
    void testRemoveWithDeepSuccessor() {
        // Fall 2: Löschen mit ZWEI Kindern, wobei der Nachfolger tiefer im rechten Teilbaum liegt.
        // Dies zwingt findMin zu einer iterativen Suche.
        // Baumstruktur: 20 (Remove) -> 10, 30 -> 25 (Successor) -> 21
        bst.insert(20, "Remove Me");
        bst.insert(10, "Left");
        bst.insert(30, "Right");
        bst.insert(25, "Successor"); // Inorder-Successor von 20
        bst.insert(21, "Deep Left of Successor"); // Knoten, der beweist, dass findMin korrekt war

        bst.remove(20); // Entferne 20

        assertEquals(4, bst.size());
        assertFalse(bst.contains(20));

        // Der Successor (25) muss die Stelle von 20 eingenommen haben.
        assertEquals("Successor", bst.get(25), "Successor must take place of removed node.");

        // Der Knoten 21 muss noch als Kind von 25 im rechten Teilbaum vorhanden sein.
        assertTrue(bst.contains(21));
    }

    @Test
    void testSuccessfulRemovalCodePath() {
        // Testet explizit, dass der Code-Pfad ohne Ausnahme durchlaufen wird.
        bst.insert(100, "A");
        bst.insert(50, "B");

        // Wenn remove(50) erfolgreich ist: sizePre=2, size=1.
        // Die Abfrage 'if (sizePre == size)' in remove() muss FALSE sein.
        bst.remove(50);

        assertEquals(1, bst.size());
        assertFalse(bst.contains(50));
    }


    @Test
    void testRemoveNonExistentKey_ExceptionAndSizeCheck() {
        // Testet das Löschen eines nicht existierenden Schlüssels.
        bst.insert(10, "A");
        int sizePre = bst.size();

        // Prüft, ob die NoSuchElementException ausgelöst wird (Fehlerfall in remove())
        assertThrows(NoSuchElementException.class, () -> bst.remove(99));

        // Prüft, ob der Baum unversehrt geblieben ist
        assertEquals(sizePre, bst.size(), "Size must not change if remove fails.");
        assertTrue(bst.contains(10));
    }

    // --- Tests zur Internen Pfadlänge (IPL) und Reset ---

    @Test
    void testInternalPathLength_Simple() {
        // Testet die korrekte Berechnung der internen Pfadlänge (IPL) während des Einfügens.
        // Tiefe: 0  | 10
        bst.insert(10, "Root");
        // Tiefe: 1  | 5, 15
        bst.insert(5, "Left");
        bst.insert(15, "Right");
        // Tiefe: 2  | 2
        bst.insert(2, "LeftLeft");
        // Erwartet: 0 + 1 + 1 + 2 = 4
        assertEquals(4, bst.getInternalPathLength(), "IPL calculation error.");
    }

    @Test
    void testReset() {
        // Testet die reset()-Funktion, die den Baum auf den leeren Zustand zurücksetzt.
        bst.insert(10, "A");
        bst.insert(5, "B");
        bst.reset();

        assertEquals(0, bst.size(), "Size must be 0 after reset.");
        assertEquals(0, bst.getInternalPathLength(), "IPL must be 0 after reset.");
        assertFalse(bst.contains(10), "Tree must be empty after reset.");
    }

    // --- Hilfsmethoden Test: toString() ---

    @Test
    void testToStringStructure() {
        // Testet die korrekte Ausgabe der toString()-Methode (horizontaler Baum)
        bst.insert(10, "E10");
        bst.insert(5, "E5");
        bst.insert(15, "E15");

        // Erwartete Struktur (Reverse In-Order, inklusive Null-Knoten für die Tiefe)
        String expectedStrict = "BinaryST" +
                "\n    [{null}]" + // Rechts von 15
                "\n  [E15]" +      // Knoten 15
                "\n    [{null}]" + // Links von 15
                "\n[E10]" +        // Wurzel 10
                "\n    [{null}]" + // Rechts von 5
                "\n  [E5]" +       // Knoten 5
                "\n    [{null}]\n"; // Links von 5

        String actual = bst.toString();

        // Einfache Überprüfung auf die Existenz der Hauptknoten
        assertTrue(actual.contains("[E15]"));
        assertTrue(actual.contains("[E10]"));
        assertTrue(actual.contains("[E5]"));

        // Strikte Überprüfung der Formatierung und Struktur
        assertEquals(expectedStrict.trim(), actual.trim(), "BST toString() output does not match expected reverse in-order structure.");
    }

    // --- Generizitäts-Tests (String-Schlüssel) ---

    @Test
    void testStringInsertion() {
        // Prüft, ob der BST korrekt mit String-Schlüsseln (K) arbeitet (Generizität)
        BSTree<String, String> stringBst = new BSTree<>();
        stringBst.insert("m", "Element 1"); // Mitte
        stringBst.insert("e", "Element 2"); // Links von m
        stringBst.insert("z", "Element 3"); // Rechts von m

        assertTrue(stringBst.contains("m"));
        assertTrue(stringBst.contains("e"));
    }

    @Test
    void testStringRemovalSequence() {
        // Prüft Löschen mit String-Schlüsseln, einschließlich Randfällen.
        BSTree<String, String> stringBst = new BSTree<>();
        stringBst.insert("a", "Element1");
        stringBst.remove("a");
        assertFalse(stringBst.contains("a"), "Root must be removed.");

        // Testet Einfügen nach Löschen, um sicherzustellen, dass die Struktur intakt ist
        stringBst.insert("h", "Element1");
        stringBst.insert("a", "Element2");
        stringBst.insert("d", "Element3");

        assertTrue(stringBst.contains("h"));
        assertTrue(stringBst.contains("a"));
    }

    // --- Traversierungs-Tests (Iterativ & Rekursiv) ---

    @Test
    void testTraverseS_PreOrder() {
        // Testet die iterative Pre-Order-Traversierung (Wurzel -> Links -> Rechts)
        // Baum: 10(Wurzel), 5(L), 15(R), 2(LL), 7(LR)
        bst.insert(10, "10");
        bst.insert(5, "5");
        bst.insert(15, "15");
        bst.insert(2, "2");
        bst.insert(7, "7");

        StringBuilder sb = new StringBuilder();
        // Erwartete Reihenfolge: 10, 5, 2, 7, 15
        bst.traverseS(element -> sb.append(element).append(" "));

        assertEquals("10 5 2 7 15 ", sb.toString(), "Pre-Order sequence failed.");
    }

    @Test
    void testTraverseS_EmptyTree() {
        // Testet leeren Baum für traverseS (darf nicht abstürzen)
        StringBuilder sb = new StringBuilder();
        bst.traverseS(e -> sb.append(e));
        assertEquals("", sb.toString());
    }

    @Test
    void testTraverseQ_LevelOrder() {
        // Testet die iterative Level-Order-Traversierung (Breitensuche - Ebene für Ebene)
        // Baum: Ebene 0: 10; Ebene 1: 5, 15; Ebene 2: 2, 7, 12, 20
        bst.insert(10, "10");
        bst.insert(5, "5");
        bst.insert(15, "15");
        bst.insert(2, "2");
        bst.insert(7, "7");
        bst.insert(12, "12");
        bst.insert(20, "20");

        StringBuilder sb = new StringBuilder();
        // Erwartete Reihenfolge: 10, 5, 15, 2, 7, 12, 20
        bst.traverseQ(element -> sb.append(element).append(" "));

        assertEquals("10 5 15 2 7 12 20 ", sb.toString(), "Level-Order sequence failed.");
    }

    @Test
    void testTraverseQ_EmptyTree() {
        // Testet leeren Baum für traverseQ
        StringBuilder sb = new StringBuilder();
        bst.traverseQ(e -> sb.append(e));
        assertEquals("", sb.toString());
    }

    @Test
    void testVisit_InOrder() {
        // Testet die rekursive In-Order-Traversierung (Links -> Wurzel -> Rechts)
        // Baum: 10(Wurzel), 5(L), 15(R), 2(LL), 7(LR)
        bst.insert(10, "10");
        bst.insert(5, "5");
        bst.insert(15, "15");
        bst.insert(2, "2");
        bst.insert(7, "7");

        StringBuilder sb = new StringBuilder();
        // Erwartete Reihenfolge: 2, 5, 7, 10, 15 (immer sortiert im BST)
        bst.visit(element -> sb.append(element).append(" "));

        assertEquals("2 5 7 10 15 ", sb.toString(), "In-Order sequence failed (not sorted).");
    }

    @Test
    void testVisit_EmptyTree() {
        // Testet leeren Baum für visit (darf nicht abstürzen)
        StringBuilder sb = new StringBuilder();
        bst.visit(e -> sb.append(e));
        assertEquals("", sb.toString());
    }
}