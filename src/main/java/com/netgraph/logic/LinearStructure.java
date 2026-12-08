package com.netgraph.logic;

import net.datastructures.ArrayQueue;
import net.datastructures.ArrayStack;
import net.datastructures.CircularlyLinkedList;
import net.datastructures.DoublyLinkedList;
import net.datastructures.LinkedCircularQueue;
import net.datastructures.LinkedQueue;
import net.datastructures.LinkedStack;
import net.datastructures.SinglyLinkedList;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Envoltorio de las estructuras LINEALES de la libreria net.datastructures.
 * Cada instancia expone sus operaciones, el contenido actual (para dibujarlo)
 * y mensajes de resultado. No depende de JavaFX.
 */
public class LinearStructure {

    /** Operacion disponible en la estructura. */
    public static class Op {
        public final String name;
        public final boolean needsValue;
        final Function<String, String> action;

        Op(String name, boolean needsValue, Function<String, String> action) {
            this.name = name;
            this.needsValue = needsValue;
            this.action = action;
        }
    }

    /** Tipos de estructura soportados. */
    public enum Kind {
        PILA_ENLAZADA("Pila (LinkedStack)", Layout.VERTICAL),
        PILA_ARREGLO("Pila con arreglo (ArrayStack, cap. 8)", Layout.VERTICAL),
        COLA_ENLAZADA("Cola (LinkedQueue)", Layout.HORIZONTAL),
        COLA_ARREGLO("Cola con arreglo (ArrayQueue, cap. 8)", Layout.HORIZONTAL),
        LISTA_SIMPLE("Lista simplemente enlazada (SinglyLinkedList)", Layout.HORIZONTAL),
        LISTA_DOBLE("Lista doblemente enlazada (DoublyLinkedList)", Layout.HORIZONTAL_DOUBLE),
        LISTA_CIRCULAR("Lista circular (CircularlyLinkedList)", Layout.HORIZONTAL_CIRCULAR),
        COLA_CIRCULAR("Cola circular (LinkedCircularQueue)", Layout.HORIZONTAL_CIRCULAR);

        public final String label;
        public final Layout layout;

        Kind(String label, Layout layout) {
            this.label = label;
            this.layout = layout;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    /** Como debe dibujarse. */
    public enum Layout { VERTICAL, HORIZONTAL, HORIZONTAL_DOUBLE, HORIZONTAL_CIRCULAR }

    public static final int ARRAY_CAPACITY = 8;

    private final Kind kind;
    private final List<Op> ops = new ArrayList<>();
    private final Supplier<String> printer;   // toString() de la estructura
    private final String complexity;

    public LinearStructure(Kind kind) {
        this.kind = kind;
        switch (kind) {
            case PILA_ENLAZADA: {
                LinkedStack<String> s = new LinkedStack<>();
                stackOps(s);
                printer = s::toString;
                complexity = "push / pop / top: O(1)";
                break;
            }
            case PILA_ARREGLO: {
                ArrayStack<String> s = new ArrayStack<>(ARRAY_CAPACITY);
                ops.add(new Op("push", true, v -> {
                    try {
                        s.push(v);
                        return "push(" + v + ")";
                    } catch (IllegalStateException ex) {
                        return "Desbordamiento: la pila esta llena (capacidad " + ARRAY_CAPACITY + ")";
                    }
                }));
                ops.add(new Op("pop", false, x -> {
                    String r = s.pop();
                    return r == null ? "La pila esta vacia" : "pop() -> " + r;
                }));
                ops.add(new Op("top", false, x -> {
                    String r = s.top();
                    return r == null ? "La pila esta vacia" : "top() -> " + r;
                }));
                printer = s::toString;
                complexity = "push / pop / top: O(1) (capacidad fija)";
                break;
            }
            case COLA_ENLAZADA: {
                LinkedQueue<String> q = new LinkedQueue<>();
                queueOps(q);
                printer = q::toString;
                complexity = "enqueue / dequeue / first: O(1)";
                break;
            }
            case COLA_ARREGLO: {
                ArrayQueue<String> q = new ArrayQueue<>(ARRAY_CAPACITY);
                ops.add(new Op("enqueue", true, v -> {
                    try {
                        q.enqueue(v);
                        return "enqueue(" + v + ")";
                    } catch (IllegalStateException ex) {
                        return "Desbordamiento: la cola esta llena (capacidad " + ARRAY_CAPACITY + ")";
                    }
                }));
                ops.add(new Op("dequeue", false, x -> {
                    String r = q.dequeue();
                    return r == null ? "La cola esta vacia" : "dequeue() -> " + r;
                }));
                ops.add(new Op("first", false, x -> {
                    String r = q.first();
                    return r == null ? "La cola esta vacia" : "first() -> " + r;
                }));
                printer = q::toString;
                complexity = "enqueue / dequeue / first: O(1) (arreglo circular)";
                break;
            }
            case LISTA_SIMPLE: {
                SinglyLinkedList<String> l = new SinglyLinkedList<>();
                ops.add(new Op("addFirst", true, v -> { l.addFirst(v); return "addFirst(" + v + ")"; }));
                ops.add(new Op("addLast", true, v -> { l.addLast(v); return "addLast(" + v + ")"; }));
                ops.add(new Op("removeFirst", false, x -> {
                    String r = l.removeFirst();
                    return r == null ? "La lista esta vacia" : "removeFirst() -> " + r;
                }));
                ops.add(new Op("first", false, x -> l.isEmpty() ? "La lista esta vacia" : "first() -> " + l.first()));
                ops.add(new Op("last", false, x -> l.isEmpty() ? "La lista esta vacia" : "last() -> " + l.last()));
                printer = l::toString;
                complexity = "addFirst, addLast, removeFirst: O(1)";
                break;
            }
            case LISTA_DOBLE: {
                DoublyLinkedList<String> l = new DoublyLinkedList<>();
                ops.add(new Op("addFirst", true, v -> { l.addFirst(v); return "addFirst(" + v + ")"; }));
                ops.add(new Op("addLast", true, v -> { l.addLast(v); return "addLast(" + v + ")"; }));
                ops.add(new Op("removeFirst", false, x -> {
                    String r = l.removeFirst();
                    return r == null ? "La lista esta vacia" : "removeFirst() -> " + r;
                }));
                ops.add(new Op("removeLast", false, x -> {
                    String r = l.removeLast();
                    return r == null ? "La lista esta vacia" : "removeLast() -> " + r;
                }));
                ops.add(new Op("first", false, x -> l.isEmpty() ? "La lista esta vacia" : "first() -> " + l.first()));
                ops.add(new Op("last", false, x -> l.isEmpty() ? "La lista esta vacia" : "last() -> " + l.last()));
                printer = l::toString;
                complexity = "todas las operaciones en los extremos: O(1)";
                break;
            }
            case LISTA_CIRCULAR: {
                CircularlyLinkedList<String> l = new CircularlyLinkedList<>();
                ops.add(new Op("addFirst", true, v -> { l.addFirst(v); return "addFirst(" + v + ")"; }));
                ops.add(new Op("addLast", true, v -> { l.addLast(v); return "addLast(" + v + ")"; }));
                ops.add(new Op("removeFirst", false, x -> {
                    String r = l.removeFirst();
                    return r == null ? "La lista esta vacia" : "removeFirst() -> " + r;
                }));
                ops.add(new Op("rotate", false, x -> {
                    if (l.isEmpty()) return "La lista esta vacia";
                    l.rotate();
                    return "rotate(): el primero pasa al final";
                }));
                ops.add(new Op("first", false, x -> l.isEmpty() ? "La lista esta vacia" : "first() -> " + l.first()));
                ops.add(new Op("last", false, x -> l.isEmpty() ? "La lista esta vacia" : "last() -> " + l.last()));
                printer = l::toString;
                complexity = "addFirst, addLast, removeFirst, rotate: O(1)";
                break;
            }
            case COLA_CIRCULAR:
            default: {
                LinkedCircularQueue<String> q = new LinkedCircularQueue<>();
                queueOps(q);
                ops.add(new Op("rotate", false, x -> {
                    if (q.isEmpty()) return "La cola esta vacia";
                    q.rotate();
                    return "rotate(): el frente pasa al final";
                }));
                printer = q::toString;
                complexity = "enqueue / dequeue / rotate: O(1)";
                break;
            }
        }
    }

    private void stackOps(LinkedStack<String> s) {
        ops.add(new Op("push", true, v -> { s.push(v); return "push(" + v + ")"; }));
        ops.add(new Op("pop", false, x -> {
            String r = s.pop();
            return r == null ? "La pila esta vacia" : "pop() -> " + r;
        }));
        ops.add(new Op("top", false, x -> {
            String r = s.top();
            return r == null ? "La pila esta vacia" : "top() -> " + r;
        }));
    }

    private void queueOps(net.datastructures.Queue<String> q) {
        ops.add(new Op("enqueue", true, v -> { q.enqueue(v); return "enqueue(" + v + ")"; }));
        ops.add(new Op("dequeue", false, x -> {
            String r = q.dequeue();
            return r == null ? "La cola esta vacia" : "dequeue() -> " + r;
        }));
        ops.add(new Op("first", false, x -> {
            String r = q.first();
            return r == null ? "La cola esta vacia" : "first() -> " + r;
        }));
    }

    public Kind kind() { return kind; }

    public List<Op> operations() { return ops; }

    public String complexity() { return complexity; }

    /** Ejecuta una operacion; devuelve el mensaje para la bitacora. */
    public String execute(Op op, String value) {
        if (op.needsValue) {
            if (value == null || value.isBlank())
                return "Escribe un valor para " + op.name;
            if (value.contains(","))
                return "El valor no puede contener comas";
            value = value.trim();
        }
        return op.action.apply(value);
    }

    /** Elementos actuales en el orden en que los imprime la libreria. */
    public List<String> items() {
        String s = printer.get();
        s = s.substring(1, s.length() - 1);        // quitar ( )
        List<String> out = new ArrayList<>();
        if (s.isEmpty()) return out;
        for (String part : s.split(", ")) out.add(part);
        return out;
    }
}
