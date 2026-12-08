package com.netgraph.logic;

import net.datastructures.AVLTreeMap;
import net.datastructures.Entry;
import net.datastructures.LinkedBinaryTree;
import net.datastructures.Position;
import net.datastructures.RBTreeMap;
import net.datastructures.SplayTreeMap;
import net.datastructures.TreeMap;

import java.util.ArrayList;
import java.util.List;

/**
 * Laboratorio de ARBOLES. Usa los mapas ordenados de la libreria
 * (TreeMap, AVLTreeMap, RBTreeMap, SplayTreeMap) y, para los recorridos,
 * LinkedBinaryTree (preorder, inorder, postorder, breadthfirst).
 * No depende de JavaFX.
 */
public class TreeLab {

    public enum Kind {
        BST("Arbol binario de busqueda (TreeMap)"),
        AVL("Arbol AVL (AVLTreeMap)"),
        RB("Arbol rojinegro (RBTreeMap)"),
        SPLAY("Arbol splay (SplayTreeMap)");

        public final String label;

        Kind(String label) { this.label = label; }

        @Override
        public String toString() { return label; }
    }

    /** Copia inmutable de un nodo interno del arbol, lista para dibujar. */
    public static class Node {
        public final int key;
        public final boolean red;
        public Node left, right;

        Node(int key, boolean red) {
            this.key = key;
            this.red = red;
        }
    }

    /** Acceso (protegido en la libreria) a la estructura interna. */
    private interface Exposed {
        Node snapshot();
    }

    // ---- Subclases que exponen la raiz del arbol interno de la libreria ----

    private static Node build(TreeMap<Integer, Integer> map, Position<Entry<Integer, Integer>> p,
                              java.util.function.Function<Position<Entry<Integer, Integer>>, Boolean> isRed,
                              Access acc) {
        if (acc.isExternal(p)) return null;               // centinela: no se dibuja
        Node n = new Node(acc.key(p), isRed.apply(p));
        n.left = build(map, acc.left(p), isRed, acc);
        n.right = build(map, acc.right(p), isRed, acc);
        return n;
    }

    private interface Access {
        boolean isExternal(Position<Entry<Integer, Integer>> p);
        int key(Position<Entry<Integer, Integer>> p);
        Position<Entry<Integer, Integer>> left(Position<Entry<Integer, Integer>> p);
        Position<Entry<Integer, Integer>> right(Position<Entry<Integer, Integer>> p);
    }

    private static class Bst extends TreeMap<Integer, Integer> implements Exposed {
        public Node snapshot() {
            return build(this, root(), p -> false, new Access() {
                public boolean isExternal(Position<Entry<Integer, Integer>> p) { return Bst.this.isExternal(p); }
                public int key(Position<Entry<Integer, Integer>> p) { return p.getElement().getKey(); }
                public Position<Entry<Integer, Integer>> left(Position<Entry<Integer, Integer>> p) { return Bst.this.left(p); }
                public Position<Entry<Integer, Integer>> right(Position<Entry<Integer, Integer>> p) { return Bst.this.right(p); }
            });
        }
    }

    private static class Avl extends AVLTreeMap<Integer, Integer> implements Exposed {
        public Node snapshot() {
            return build(this, root(), p -> false, new Access() {
                public boolean isExternal(Position<Entry<Integer, Integer>> p) { return Avl.this.isExternal(p); }
                public int key(Position<Entry<Integer, Integer>> p) { return p.getElement().getKey(); }
                public Position<Entry<Integer, Integer>> left(Position<Entry<Integer, Integer>> p) { return Avl.this.left(p); }
                public Position<Entry<Integer, Integer>> right(Position<Entry<Integer, Integer>> p) { return Avl.this.right(p); }
            });
        }
    }

    private static class Rb extends RBTreeMap<Integer, Integer> implements Exposed {
        public Node snapshot() {
            // convencion de la libreria: aux = 1 -> rojo, 0 -> negro
            return build(this, root(), p -> tree.getAux(p) == 1, new Access() {
                public boolean isExternal(Position<Entry<Integer, Integer>> p) { return Rb.this.isExternal(p); }
                public int key(Position<Entry<Integer, Integer>> p) { return p.getElement().getKey(); }
                public Position<Entry<Integer, Integer>> left(Position<Entry<Integer, Integer>> p) { return Rb.this.left(p); }
                public Position<Entry<Integer, Integer>> right(Position<Entry<Integer, Integer>> p) { return Rb.this.right(p); }
            });
        }
    }

    private static class Splay extends SplayTreeMap<Integer, Integer> implements Exposed {
        public Node snapshot() {
            return build(this, root(), p -> false, new Access() {
                public boolean isExternal(Position<Entry<Integer, Integer>> p) { return Splay.this.isExternal(p); }
                public int key(Position<Entry<Integer, Integer>> p) { return p.getElement().getKey(); }
                public Position<Entry<Integer, Integer>> left(Position<Entry<Integer, Integer>> p) { return Splay.this.left(p); }
                public Position<Entry<Integer, Integer>> right(Position<Entry<Integer, Integer>> p) { return Splay.this.right(p); }
            });
        }
    }

    // ------------------------------------------------------------------

    private final Kind kind;
    private final TreeMap<Integer, Integer> map;

    public TreeLab(Kind kind) {
        this.kind = kind;
        switch (kind) {
            case AVL:   map = new Avl();   break;
            case RB:    map = new Rb();    break;
            case SPLAY: map = new Splay(); break;
            case BST:
            default:    map = new Bst();   break;
        }
    }

    public Kind kind() { return kind; }

    /** Inserta una clave. Devuelve false si ya existia. */
    public boolean insert(int key) {
        boolean existed = map.get(key) != null;
        map.put(key, key);
        return !existed;
    }

    /** Elimina una clave. Devuelve false si no existia. */
    public boolean remove(int key) {
        if (map.get(key) == null) return false;
        map.remove(key);
        return true;
    }

    /** Camino (claves visitadas desde la raiz) que seguiria la busqueda de key. */
    public List<Integer> searchPath(int key) {
        List<Integer> path = new ArrayList<>();
        Node n = snapshot();
        while (n != null) {
            path.add(n.key);
            if (key == n.key) break;
            n = key < n.key ? n.left : n.right;
        }
        return path;
    }

    /** Busca la clave con get() de la libreria (en un splay reorganiza el arbol). */
    public boolean search(int key) {
        return map.get(key) != null;
    }

    public int size() { return map.size(); }

    public void clear() {
        // las estructuras de la libreria no tienen clear(): se vacian eliminando claves
        List<Integer> keys = new ArrayList<>();
        for (Entry<Integer, Integer> e : map.entrySet()) keys.add(e.getKey());
        for (int k : keys) map.remove(k);
    }

    public Node snapshot() {
        return ((Exposed) map).snapshot();
    }

    /** Reconstruye el arbol como LinkedBinaryTree para usar sus recorridos. */
    public LinkedBinaryTree<Integer> toLinkedBinaryTree() {
        LinkedBinaryTree<Integer> t = new LinkedBinaryTree<>();
        Node root = snapshot();
        if (root != null) fill(t, t.addRoot(root.key), root);
        return t;
    }

    private void fill(LinkedBinaryTree<Integer> t, Position<Integer> p, Node n) {
        if (n.left != null) fill(t, t.addLeft(p, n.left.key), n.left);
        if (n.right != null) fill(t, t.addRight(p, n.right.key), n.right);
    }

    public int height() {
        LinkedBinaryTree<Integer> t = toLinkedBinaryTree();
        return t.isEmpty() ? -1 : t.height(t.root());
    }

    /** Recorrido: "preorden", "inorden", "postorden" o "por niveles". */
    public List<Integer> traversal(String type) {
        LinkedBinaryTree<Integer> t = toLinkedBinaryTree();
        Iterable<Position<Integer>> it;
        switch (type) {
            case "preorden":  it = t.preorder();     break;
            case "inorden":   it = t.inorder();      break;
            case "postorden": it = t.postorder();    break;
            default:          it = t.breadthfirst(); break;
        }
        List<Integer> out = new ArrayList<>();
        for (Position<Integer> p : it) out.add(p.getElement());
        return out;
    }
}
