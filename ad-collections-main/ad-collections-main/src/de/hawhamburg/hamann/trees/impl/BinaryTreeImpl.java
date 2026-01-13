package de.hawhamburg.hamann.trees.impl;

import de.hawhamburg.hamann.trees.BinaryTree;

import java.util.function.Consumer;
import java.util.Stack; // Wird für die iterative Traversierung benötigt

/**
 *
 * Implementierung des BinaryTree Interfaces, wobei jede Instanz einen einzelnen Knoten
 * (mit seinen Referenzen auf die Teilbäume) im Baum repräsentiert.
 * * Basierend auf der Vorlesung werden alle Traversierungsmethoden iterativ mit Stacks implementiert.
 * * @param <Data> Der Typ der im Knoten gespeicherten Daten.
 */
public class BinaryTreeImpl<Data> implements BinaryTree<Data> {
    private Data data; // Die im Knoten gespeicherten Daten
    private BinaryTree<Data> leftNode;// Referenz auf den linken Teilbaum/Knoten

    private BinaryTree<Data> rightNode; // Referenz auf den rechten Teilbaum/Knoten

    /**
     * Konstruktor für einen neuen Knoten (initial ein Blattknoten, da keine Kinder).
     * @param data Die im Knoten zu speichernden Daten.
     */
    public BinaryTreeImpl(Data data) {
        this.data = data;
        this.leftNode = null;
        this.rightNode = null;
    }

    // ---  Getter und Setter zur Verwaltung der Knoteninformationen und der Baumstruktur. ---

    @Override
    public Data getData() {
        return data;
    }

    @Override
    public void setData(Data data) {
        this.data = data;
    }

    @Override
    public BinaryTree<Data> getLeftNode() {
        return leftNode;
    }

    @Override
    public void setLeftNode(BinaryTree<Data> tree) {
        // Hier wird ein neuer (linker) Teilbaum gesetzt.
        this.leftNode = tree;
    }

    @Override
    public BinaryTree<Data> getRightNode() {
        return rightNode;
    }

    @Override
    public void setRightNode(BinaryTree<Data> tree) {
        // Hier wird ein neuer (rechter) Teilbaum gesetzt.
        this.rightNode = tree;
    }

    // --- Hilfsmethode ---

    @Override
    public boolean isLeaf() {
        // Ein Knoten ist ein Blatt, wenn er keine linken und keine rechten Kinder hat.
        return leftNode == null && rightNode == null;
    }

    // --- ITERATIVE TRAVERSIERUNGEN ---
    // Die Implementierung nutzt Stacks, die dem LIFO (Last-In, First-Out) Prinzip folgen
    // beim Durchlaufen der Baumstruktur

    @Override
    //Dieser Algorithmus führt eine Tiefensuche (DFS) durch und
    // verwendet einen Stack, um die Reihenfolge sicherzustellen.
    public void visitPreOrder(Consumer<BinaryTree<Data>> visitor) {
        // Pre-Order: Wurzel -> Links -> Rechts (iterativ mit einem Stack)
        Stack<BinaryTree<Data>> stack = new Stack<>();
        stack.push(this); // Beginne die Traversierung mit dem aktuellen Knoten (Wurzel des Teilbaums)

        while (!stack.isEmpty()) {
            BinaryTree<Data> current = stack.pop();

            // 1. Visit Root (Wurzel zuerst verarbeiten, daher Pre-Order)
            visitor.accept(current);

            // 2. Push Right first, then Left (LIFO-Prinzip!)
            // Da Left zuerst verarbeitet werden soll, muss es ZULETZT auf den Stack.
            if (current.getRightNode() != null) {
                stack.push(current.getRightNode());
            }
            if (current.getLeftNode() != null) {
                stack.push(current.getLeftNode());
            }
        }
    }

    @Override
    //Dieser Algorithmus ist die klassische iterative Methode,
    // um die Knoten in der Mitte zu verarbeiten. Er verwendet ebenfalls einen Stack.
    public void visitInOrder(Consumer<BinaryTree<Data>> visitor) {
        // In-Order: Links -> Wurzel -> Rechts (iterativ mit einem Stack)
        Stack<BinaryTree<Data>> stack = new Stack<>();
        BinaryTree<Data> current = this; // Startknoten

        while (current != null || !stack.isEmpty()) {
            //Die innere while Schleife schiebt alle Knoten des linken Pfades auf den Stack,
            // bis sie ein null erreicht.
            while (current != null) {
                stack.push(current);
                current = current.getLeftNode();
            }

            // 2. Wurzel: Entnehme den obersten Knoten. Dies ist der linkeste Element im aktuellen Subbaum.
            current = stack.pop();

            // 3. Visit Root (Besuchen des Knotens erfolgt in der Mitte der Traversierung)
            visitor.accept(current); // und der oberste Knoten  verarbeitet

            // 4. Rechts: Wechsle zum rechten Kind. Im nächsten Schleifendurchlauf wird dessen linker Rand (Schritt 1) verarbeitet.
            current = current.getRightNode();
        }
    }

    @Override
    //Dieser Algorithmus verarbeitet die Wurzel als Letztes.
    // Sie verwenden die Standardtechnik mit zwei Stacks.
    public void visitPostOrder(Consumer<BinaryTree<Data>> visitor) {
        // Post-Order: Links -> Rechts -> Wurzel (iterativ mit zwei Stacks)

        // Stack 1 wird benutzt, um die Knoten in der Reihenfolge Wurzel → Rechts → Links
        // zu speichern. Um diese Reihenfolge zu erzeugen, wird das linke Kind zuerst gepusht,
        // und das rechte Kind danach.

        // Stack 2 (Umkehrung und Ausgabe):
        // Alle Knoten werden von Stack 1 auf Stack 2 verschoben.
        // Durch dieses doppelte LIFO-Prinzip wird die Reihenfolge von Wurzel → Rechts → Links
        // automatisch zur gewünschten Links → Rechts → Wurzel umgekehrt.
        // Im letzten Schritt werden die Knoten von Stack 2 entnommen (gepoppt) und ausgegeben.

        Stack<BinaryTree<Data>> stack1 = new Stack<>();
        Stack<BinaryTree<Data>> stack2 = new Stack<>();

        stack1.push(this); // Starte mit der Wurzel

        // 1. Phase: Befülle stack2 in umgekehrter Post-Order (Wurzel, Rechts, Links)
        while (!stack1.isEmpty()) {
            BinaryTree<Data> current = stack1.pop();
            stack2.push(current); // Knoten auf Stack 2 legen (LIFO)

            // Push Left: Linkes Kind zuerst auf Stack 1.
            // (Wird als letztes in Stack 2 landen, daher das Links-Element in der finalen Reihenfolge)
            if (current.getLeftNode() != null) {
                stack1.push(current.getLeftNode());
            }
            // Push Right: Rechtes Kind danach auf Stack 1.
            // (Wird als vorletztes in Stack 2 landen, daher das Rechts-Element in der finalen Reihenfolge)
            if (current.getRightNode() != null) {
                stack1.push(current.getRightNode());
            }
        }

        // 2. Phase: Ausgabe von Stack 2 ergibt die korrekte Post-Order Reihenfolge
        // Durch das Entnehmen (Pop) von Stack 2 wird die gesammelte umgekehrte Reihenfolge korrigiert.
        while (!stack2.isEmpty()) {
            visitor.accept(stack2.pop());
        }
    }
}