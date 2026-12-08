package com.netgraph.ui;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.paint.Color;

import java.util.function.Supplier;

/** Modulos de la aplicacion accesibles desde el menu principal. */
public enum AppModule {

    LINEALES("Estructuras lineales", "Pilas, colas y listas (simple, doble y circular).",
            Theme.ACCENT, LinearView::new, IconFactory::linear),
    ARBOLES("Arboles", "BST, AVL, rojinegro y splay con recorridos animados.",
            Theme.BLUE, BinaryTreeView::new, IconFactory::tree),
    GRAFOS("Grafos", "Dibuja un grafo y ejecuta BFS, DFS, Dijkstra, Kruskal y orden topologico.",
            Theme.ORANGE, GraphView::new, IconFactory::graph),
    ORDENAMIENTO("Ordenamiento y busqueda", "Animacion de 5 algoritmos, busqueda lineal/binaria y recursion.",
            Theme.RED, SortSearchView::new, IconFactory::sort);

    public final String title;
    public final String description;
    public final Color color;
    private final Supplier<Parent> factory;
    private final java.util.function.Function<Color, Node> icon;

    AppModule(String title, String description, Color color, Supplier<Parent> factory,
              java.util.function.Function<Color, Node> icon) {
        this.title = title;
        this.description = description;
        this.color = color;
        this.factory = factory;
        this.icon = icon;
    }

    public Parent createView() { return factory.get(); }

    public Node createIcon() { return icon.apply(color); }
}
