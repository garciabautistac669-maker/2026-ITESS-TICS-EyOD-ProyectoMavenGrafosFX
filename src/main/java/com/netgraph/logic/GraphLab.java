package com.netgraph.logic;

import net.datastructures.AdjacencyMapGraph;
import net.datastructures.Edge;
import net.datastructures.Graph;
import net.datastructures.GraphAlgorithms;
import net.datastructures.LinkedQueue;
import net.datastructures.Map;
import net.datastructures.Position;
import net.datastructures.PositionalList;
import net.datastructures.Vertex;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;

/**
 * Laboratorio de GRAFOS sobre AdjacencyMapGraph y GraphAlgorithms de la libreria.
 * Los vertices son etiquetas (String) y las aristas llevan un peso entero.
 * No depende de JavaFX.
 */
public class GraphLab {

    public enum Algorithm {
        BFS("Recorrido en anchura (BFS)", false, false),
        DFS("Recorrido en profundidad (DFS)", false, false),
        DIJKSTRA("Caminos minimos (Dijkstra)", false, true),
        MST("Arbol de expansion minima (Kruskal)", true, false),
        TOPO("Orden topologico (grafo dirigido)", true, false);

        public final String label;
        /** true si NO necesita vertice origen. */
        public final boolean noSource;
        public final boolean usesDestination;

        Algorithm(String label, boolean noSource, boolean usesDestination) {
            this.label = label;
            this.noSource = noSource;
            this.usesDestination = usesDestination;
        }

        @Override
        public String toString() { return label; }
    }

    /** Arista resaltada (u -> v). */
    public static class EdgeRef {
        public final String from, to;

        EdgeRef(String from, String to) {
            this.from = from;
            this.to = to;
        }
    }

    /** Resultado de ejecutar un algoritmo. */
    public static class Result {
        public final List<String> order = new ArrayList<>();            // vertices en orden de visita
        public final List<EdgeRef> edges = new ArrayList<>();           // aristas del arbol / camino
        public final java.util.Map<String, String> labels = new LinkedHashMap<>(); // etiqueta extra por vertice
        public String summary = "";
    }

    private boolean directed;
    private Graph<String, Integer> g;
    private final java.util.Map<String, Vertex<String>> vertices = new LinkedHashMap<>();

    public GraphLab(boolean directed) {
        this.directed = directed;
        this.g = new AdjacencyMapGraph<>(directed);
    }

    public boolean isDirected() { return directed; }

    /** Cambia entre dirigido y no dirigido reconstruyendo el grafo. */
    public void setDirected(boolean directed) {
        if (this.directed == directed) return;
        List<String[]> es = edgeList();
        List<String> vs = new ArrayList<>(vertices.keySet());
        this.directed = directed;
        this.g = new AdjacencyMapGraph<>(directed);
        vertices.clear();
        for (String v : vs) addVertex(v);
        for (String[] e : es) addEdge(e[0], e[1], Integer.parseInt(e[2]));
    }

    public Graph<String, Integer> graph() { return g; }

    public List<String> vertexNames() { return new ArrayList<>(vertices.keySet()); }

    public int numVertices() { return g.numVertices(); }

    public int numEdges() { return g.numEdges(); }

    public boolean hasVertex(String label) { return vertices.containsKey(label); }

    public boolean addVertex(String label) {
        if (label == null || label.isBlank() || vertices.containsKey(label)) return false;
        vertices.put(label, g.insertVertex(label));
        return true;
    }

    /**
     * Agrega una arista (si ya existia u-v se reemplaza el peso).
     * NOTA: AdjacencyMapGraph.removeEdge/removeVertex de la libreria lanzan
     * ClassCastException (error conocido del codigo del libro: castean Vertex[] a
     * InnerVertex[]), por eso las modificaciones destructivas se hacen reconstruyendo
     * el grafo con insertVertex/insertEdge, que si funcionan.
     */
    public boolean addEdge(String u, String v, int weight) {
        if (u.equals(v) || !vertices.containsKey(u) || !vertices.containsKey(v)) return false;
        if (g.getEdge(vertices.get(u), vertices.get(v)) == null) {
            g.insertEdge(vertices.get(u), vertices.get(v), weight);
            return true;
        }
        List<String[]> es = new ArrayList<>();
        for (String[] e : edgeList()) {
            if (sameEdge(e, u, v)) e = new String[]{e[0], e[1], String.valueOf(weight)};
            es.add(e);
        }
        rebuild(new ArrayList<>(vertices.keySet()), es);
        return true;
    }

    public void removeVertex(String label) {
        if (!vertices.containsKey(label)) return;
        List<String> vs = new ArrayList<>(vertices.keySet());
        vs.remove(label);
        List<String[]> es = new ArrayList<>();
        for (String[] e : edgeList())
            if (!e[0].equals(label) && !e[1].equals(label)) es.add(e);
        rebuild(vs, es);
    }

    public void removeEdge(String u, String v) {
        if (!vertices.containsKey(u) || !vertices.containsKey(v)) return;
        List<String[]> es = new ArrayList<>();
        for (String[] e : edgeList())
            if (!sameEdge(e, u, v)) es.add(e);
        rebuild(new ArrayList<>(vertices.keySet()), es);
    }

    private boolean sameEdge(String[] e, String u, String v) {
        boolean direct = e[0].equals(u) && e[1].equals(v);
        boolean reverse = e[0].equals(v) && e[1].equals(u);
        return directed ? direct : (direct || reverse);
    }

    private void rebuild(List<String> vs, List<String[]> es) {
        g = new AdjacencyMapGraph<>(directed);
        vertices.clear();
        for (String v : vs) vertices.put(v, g.insertVertex(v));
        for (String[] e : es)
            g.insertEdge(vertices.get(e[0]), vertices.get(e[1]), Integer.parseInt(e[2]));
    }

    public void clear() {
        g = new AdjacencyMapGraph<>(directed);
        vertices.clear();
    }

    /** Lista de aristas como {u, v, peso}. */
    public List<String[]> edgeList() {
        List<String[]> out = new ArrayList<>();
        for (Edge<Integer> e : g.edges()) {
            Vertex<String>[] ends = g.endVertices(e);
            out.add(new String[]{ends[0].getElement(), ends[1].getElement(), String.valueOf(e.getElement())});
        }
        return out;
    }

    /** Peso de la arista u-v o null. */
    public Integer weight(String u, String v) {
        Edge<Integer> e = g.getEdge(vertices.get(u), vertices.get(v));
        return e == null ? null : e.getElement();
    }

    // ------------------------------------------------------------------
    //  Algoritmos
    // ------------------------------------------------------------------

    public Result run(Algorithm alg, String source, String dest) {
        switch (alg) {
            case BFS:      return bfs(source);
            case DFS:      return dfs(source);
            case DIJKSTRA: return dijkstra(source, dest);
            case MST:      return mst();
            case TOPO:
            default:       return topological();
        }
    }

    private Result bfs(String src) {
        Result r = new Result();
        Vertex<String> s = vertices.get(src);
        if (s == null) { r.summary = "Elige un vertice origen"; return r; }
        // orden de visita con una cola de la libreria (misma logica que GraphAlgorithms.BFS)
        Set<Vertex<String>> seen = new HashSet<>();
        LinkedQueue<Vertex<String>> q = new LinkedQueue<>();
        seen.add(s);
        q.enqueue(s);
        while (!q.isEmpty()) {
            Vertex<String> u = q.dequeue();
            r.order.add(u.getElement());
            for (Edge<Integer> e : g.outgoingEdges(u)) {
                Vertex<String> v = g.opposite(u, e);
                if (seen.add(v)) q.enqueue(v);
            }
        }
        // aristas del arbol BFS con GraphAlgorithms.BFS
        Set<Vertex<String>> known = new HashSet<>();
        Map<Vertex<String>, Edge<Integer>> forest = new net.datastructures.ProbeHashMap<>();
        GraphAlgorithms.BFS(g, s, known, forest);
        addForestEdges(r, forest);
        r.summary = "BFS desde " + src + ": " + String.join(" -> ", r.order);
        return r;
    }

    private Result dfs(String src) {
        Result r = new Result();
        Vertex<String> s = vertices.get(src);
        if (s == null) { r.summary = "Elige un vertice origen"; return r; }
        dfsOrder(s, new HashSet<>(), r.order);
        Set<Vertex<String>> known = new HashSet<>();
        Map<Vertex<String>, Edge<Integer>> forest = new net.datastructures.ProbeHashMap<>();
        GraphAlgorithms.DFS(g, s, known, forest);
        addForestEdges(r, forest);
        r.summary = "DFS desde " + src + ": " + String.join(" -> ", r.order);
        return r;
    }

    /** Recursion (igual que en el libro): el orden de visita queda en 'order'. */
    private void dfsOrder(Vertex<String> u, Set<Vertex<String>> known, List<String> order) {
        known.add(u);
        order.add(u.getElement());
        for (Edge<Integer> e : g.outgoingEdges(u)) {
            Vertex<String> v = g.opposite(u, e);
            if (!known.contains(v)) dfsOrder(v, known, order);
        }
    }

    private void addForestEdges(Result r, Map<Vertex<String>, Edge<Integer>> forest) {
        for (net.datastructures.Entry<Vertex<String>, Edge<Integer>> en : forest.entrySet()) {
            Vertex<String> v = en.getKey();
            Edge<Integer> e = en.getValue();
            Vertex<String> u = g.opposite(v, e);
            r.edges.add(new EdgeRef(u.getElement(), v.getElement()));
        }
    }

    private Result dijkstra(String src, String dest) {
        Result r = new Result();
        Vertex<String> s = vertices.get(src);
        if (s == null) { r.summary = "Elige un vertice origen"; return r; }
        for (Edge<Integer> e : g.edges())
            if (e.getElement() <= 0) {
                r.summary = "Dijkstra requiere pesos positivos";
                return r;
            }
        Map<Vertex<String>, Integer> d = GraphAlgorithms.shortestPathLengths(g, s);
        Map<Vertex<String>, Edge<Integer>> tree = GraphAlgorithms.spTree(g, s, d);

        // distancias ordenadas de menor a mayor
        List<Vertex<String>> reach = new ArrayList<>();
        // OJO: la libreria deja los vertices inalcanzables con Integer.MAX_VALUE (o con un
        // valor negativo por desbordamiento); solo los de distancia >= 0 son alcanzables.
        for (net.datastructures.Entry<Vertex<String>, Integer> en : d.entrySet())
            if (reachable(en.getValue())) reach.add(en.getKey());
        reach.sort((a, b) -> Integer.compare(d.get(a), d.get(b)));
        for (Vertex<String> v : reach) {
            r.order.add(v.getElement());
            r.labels.put(v.getElement(), String.valueOf(d.get(v)));
        }
        for (Vertex<String> v : vertices.values())
            if (!r.labels.containsKey(v.getElement())) r.labels.put(v.getElement(), "inf");

        StringBuilder sb = new StringBuilder("Distancias desde " + src + ": ");
        for (String v : r.order) sb.append(v).append("=").append(r.labels.get(v)).append("  ");

        if (dest != null && vertices.containsKey(dest) && !dest.equals(src)) {
            Vertex<String> t = vertices.get(dest);
            if (d.get(t) == null || !reachable(d.get(t))) {
                sb.append("\nNo hay camino de ").append(src).append(" a ").append(dest);
            } else {
                List<String> path = new ArrayList<>();
                Vertex<String> walk = t;
                path.add(0, walk.getElement());
                while (walk != s) {
                    Edge<Integer> e = tree.get(walk);
                    Vertex<String> prev = g.opposite(walk, e);
                    r.edges.add(new EdgeRef(prev.getElement(), walk.getElement()));
                    path.add(0, prev.getElement());
                    walk = prev;
                }
                sb.append("\nCamino ").append(src).append(" -> ").append(dest).append(": ")
                  .append(String.join(" -> ", path)).append("  (costo ").append(d.get(t)).append(")");
            }
        } else {
            for (net.datastructures.Entry<Vertex<String>, Edge<Integer>> en : tree.entrySet()) {
                Vertex<String> v = en.getKey();
                if (!reachable(d.get(v))) continue;
                Vertex<String> u = g.opposite(v, en.getValue());
                r.edges.add(new EdgeRef(u.getElement(), v.getElement()));
            }
        }
        r.summary = sb.toString().trim();
        return r;
    }

    private static boolean reachable(Integer dist) {
        return dist != null && dist >= 0 && dist != Integer.MAX_VALUE;
    }

    private Result mst() {
        Result r = new Result();
        if (directed) { r.summary = "Kruskal se aplica a grafos NO dirigidos"; return r; }
        if (g.numVertices() == 0) { r.summary = "El grafo esta vacio"; return r; }
        PositionalList<Edge<Integer>> tree = GraphAlgorithms.MST(g);
        int total = 0;
        for (Position<Edge<Integer>> p : tree.positions()) {
            Edge<Integer> e = p.getElement();
            Vertex<String>[] ends = g.endVertices(e);
            r.edges.add(new EdgeRef(ends[0].getElement(), ends[1].getElement()));
            total += e.getElement();
        }
        r.summary = "Arbol de expansion minima: " + r.edges.size() + " aristas, peso total " + total
                + (r.edges.size() < g.numVertices() - 1 ? " (grafo no conexo: bosque)" : "");
        return r;
    }

    private Result topological() {
        Result r = new Result();
        if (!directed) { r.summary = "El orden topologico requiere un grafo DIRIGIDO"; return r; }
        PositionalList<Vertex<String>> topo = GraphAlgorithms.topologicalSort(g);
        for (Vertex<String> v : topo) r.order.add(v.getElement());
        if (r.order.size() < g.numVertices())
            r.summary = "El grafo tiene un ciclo: no existe orden topologico completo";
        else
            r.summary = "Orden topologico: " + String.join(" -> ", r.order);
        for (int i = 0; i < r.order.size(); i++) r.labels.put(r.order.get(i), String.valueOf(i + 1));
        return r;
    }
}
