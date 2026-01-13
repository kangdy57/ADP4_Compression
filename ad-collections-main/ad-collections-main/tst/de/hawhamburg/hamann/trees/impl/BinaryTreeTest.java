package de.hawhamburg.hamann.trees.impl;

import de.hawhamburg.hamann.trees.BinaryTree;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Umfassende JUnit 5 Tests für BinaryTreeImpl (Aufgabe 3.1).
 * Stellt die korrekte funktionale Abdeckung der Getter/Setter, der Blatt-Erkennung
 * sowie die korrekte Reihenfolge der iterativen Traversierungen sicher.
 */
public class BinaryTreeTest {

    private BinaryTree<String> root; // Der Wurzelknoten des standardmäßigen Testbaums.

    /**
     * Konfiguriert einen standardisierten, asymmetrischen Testbaum vor jeder Testmethode (@BeforeEach).
     * Die asymmetrische Struktur ist wichtig, um Fehler in der Left/Right-Logik aufzudecken.
     * * Struktur des Testbaums (Tiefe und Asymmetrie):
     * * (A)
     * * /   \
     * * (B)   (C)
     * * / \     /
     * * (D) (E) (F)
     */
    @BeforeEach
    void setUp() {
        // Blätter (Tiefe 2)
        BinaryTree<String> nodeD = new BinaryTreeImpl<>("D");
        BinaryTree<String> nodeE = new BinaryTreeImpl<>("E");
        BinaryTree<String> nodeF = new BinaryTreeImpl<>("F");

        // Interne Knoten (Tiefe 1)
        BinaryTree<String> nodeB = new BinaryTreeImpl<>("B");
        nodeB.setLeftNode(nodeD);
        nodeB.setRightNode(nodeE);

        BinaryTree<String> nodeC = new BinaryTreeImpl<>("C");
        nodeC.setLeftNode(nodeF);
        // WICHTIG: C hat absichtlich kein rechtes Kind, um Asymmetrie zu testen.
        // nodeC.setRightNode(null);

        // Wurzel (Tiefe 0)
        root = new BinaryTreeImpl<>("A");
        root.setLeftNode(nodeB);
        root.setRightNode(nodeC);
    }

    // --- Tests zur Kernfunktionalität der Knoten ---

    @Test
    void testInitialDataAndSetData() {
        // Testet den Konstruktor und getData()
        assertEquals("A", root.getData(), "Root data should be 'A'");
        // Testet die Setter-Funktionalität (setData)
        root.setData("Z");
        assertEquals("Z", root.getData(), "Data should be updated to 'Z'");
    }

    @Test
    void testGetAndSetChildren() {
        // Testet die Getter für die Kinder (getLeftNode, getRightNode) anhand des setUp-Baums
        assertEquals("B", root.getLeftNode().getData(), "Left child should be B");
        assertEquals("C", root.getRightNode().getData(), "Right child should be C");

        // Testet setLeftNode, um sicherzustellen, dass Referenzen korrekt überschrieben werden können
        BinaryTree<String> newChild = new BinaryTreeImpl<>("NEW");
        root.setLeftNode(newChild);
        assertEquals("NEW", root.getLeftNode().getData(), "Left child should be replaced");
    }

    @Test
    void testIsLeaf_FullBranchCoverage() {
        // Testet die Logik der isLeaf()-Methode in allen möglichen Konstellationen (0, 1 oder 2 Kinder).

        // Fall 1: True Leaf (Left == null && Right == null)
        BinaryTree<String> leaf = new BinaryTreeImpl<>("Leaf");
        assertTrue(leaf.isLeaf(), "Should be true for a node with no children");

        // Fall 2: Nur linkes Kind (Left != null)
        BinaryTree<String> leftOnly = new BinaryTreeImpl<>("LeftOnly");
        leftOnly.setLeftNode(new BinaryTreeImpl<>("Child"));
        assertFalse(leftOnly.isLeaf(), "Should be false for node with left child only");

        // Fall 3: Nur rechtes Kind (Right != null)
        BinaryTree<String> rightOnly = new BinaryTreeImpl<>("RightOnly");
        rightOnly.setRightNode(new BinaryTreeImpl<>("Child"));
        assertFalse(rightOnly.isLeaf(), "Should be false for node with right child only");

        // Fall 4: Beide Kinder (Left != null && Right != null)
        BinaryTree<String> fullNode = new BinaryTreeImpl<>("Full");
        fullNode.setLeftNode(new BinaryTreeImpl<>("L"));
        fullNode.setRightNode(new BinaryTreeImpl<>("R"));
        assertFalse(fullNode.isLeaf(), "Should be false for node with both children");
    }

    // --- Traversal-Helfer ---

    /**
     * Führt eine der drei Traversierungen aus und sammelt die besuchten Knotendaten.
     * Dies ist eine Hilfsfunktion, um die eigentlichen Traversal-Tests zu vereinfachen.
     */
    private List<String> getTraversalOrder(BinaryTree<String> tree, String orderType) {
        List<String> visitedOrder = new ArrayList<>();
        // Definiert den Consumer (Visitor), der die Daten des besuchten Knotens in die Liste einfügt
        Consumer<BinaryTree<String>> visitor = (node) -> visitedOrder.add(node.getData());

        // Ruft die entsprechende iterative Traversal-Methode auf
        switch (orderType) {
            case "PreOrder":
                tree.visitPreOrder(visitor);
                break;
            case "InOrder":
                tree.visitInOrder(visitor);
                break;
            case "PostOrder":
                tree.visitPostOrder(visitor);
                break;
            default:
                throw new IllegalArgumentException("Invalid order type.");
        }
        return visitedOrder;
    }

    // --- Traversierungs-Tests für den Hauptbaum ---

    @Test
    void testVisitPreOrder_ComplexTree() {
        // Testet die Pre-Order (Wurzel, Links, Rechts) an der definierten asymmetrischen Struktur.
        // Erwartet: A, B, D, E, C, F
        List<String> expected = Arrays.asList("A", "B", "D", "E", "C", "F");
        assertEquals(expected, getTraversalOrder(root, "PreOrder"), "PreOrder traversal failed.");
    }

    @Test
    void testVisitInOrder_ComplexTree() {
        // Testet die In-Order (Links, Wurzel, Rechts) an der definierten asymmetrischen Struktur.
        // Erwartet: D, B, E, A, F, C (Die Inorder-Reihenfolge bei einem BST wäre sortiert, hier nicht.)
        List<String> expected = Arrays.asList("D", "B", "E", "A", "F", "C");
        assertEquals(expected, getTraversalOrder(root, "InOrder"), "InOrder traversal failed.");
    }

    @Test
    void testVisitPostOrder_ComplexTree() {
        // Testet die Post-Order (Links, Rechts, Wurzel) an der definierten asymmetrischen Struktur.
        // Erwartet: D, E, B, F, C, A
        List<String> expected = Arrays.asList("D", "E", "B", "F", "C", "A");
        assertEquals(expected, getTraversalOrder(root, "PostOrder"), "PostOrder traversal failed.");
    }

    // --- Traversierungs-Tests für Randfälle ---

    @Test
    void testTraversal_EdgeCases() {
        // Testet Randfälle wie Einzelknoten und entartete Bäume (schiefe Bäume),
        // was entscheidend ist, um die Stabilität der iterativen Stack-Implementierungen zu prüfen.

        // Fall 1: Einzelknoten-Baum
        BinaryTree<String> singleNode = new BinaryTreeImpl<>("X");
        List<String> expectedSingle = Arrays.asList("X");
        // Bei einem Einzelknoten sind alle Traversierungsordnungen gleich
        assertEquals(expectedSingle, getTraversalOrder(singleNode, "PreOrder"), "Single Node PreOrder failed.");
        assertEquals(expectedSingle, getTraversalOrder(singleNode, "InOrder"), "Single Node InOrder failed.");
        assertEquals(expectedSingle, getTraversalOrder(singleNode, "PostOrder"), "Single Node PostOrder failed.");

        // Fall 2: Links-schiefer Baum (entarteter Baum: A -> B -> C)
        BinaryTree<String> c = new BinaryTreeImpl<>("C");
        BinaryTree<String> b = new BinaryTreeImpl<>("B");
        b.setLeftNode(c);
        BinaryTree<String> a = new BinaryTreeImpl<>("A");
        a.setLeftNode(b);
        // PreOrder und PostOrder sind bei rein schiefen Bäumen oft identisch mit Inorder-Ergebnissen
        assertEquals(Arrays.asList("A", "B", "C"), getTraversalOrder(a, "PreOrder"), "LeftSkewed PreOrder failed.");
        assertEquals(Arrays.asList("C", "B", "A"), getTraversalOrder(a, "InOrder"), "LeftSkewed InOrder failed.");
        assertEquals(Arrays.asList("C", "B", "A"), getTraversalOrder(a, "PostOrder"), "LeftSkewed PostOrder failed.");

        // Fall 3: Rechts-schiefer Baum (A -> B -> C)
        BinaryTree<String> c2 = new BinaryTreeImpl<>("C");
        BinaryTree<String> b2 = new BinaryTreeImpl<>("B");
        b2.setRightNode(c2);
        BinaryTree<String> a2 = new BinaryTreeImpl<>("A");
        a2.setRightNode(b2);
        // Bei einem rechts-schiefen Baum ist PreOrder = InOrder = A, B, C
        assertEquals(Arrays.asList("A", "B", "C"), getTraversalOrder(a2, "PreOrder"), "RightSkewed PreOrder failed.");
        assertEquals(Arrays.asList("A", "B", "C"), getTraversalOrder(a2, "InOrder"), "RightSkewed InOrder failed.");
        assertEquals(Arrays.asList("C", "B", "A"), getTraversalOrder(a2, "PostOrder"), "RightSkewed PostOrder failed.");
    }
}