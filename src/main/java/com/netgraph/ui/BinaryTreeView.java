package com.netgraph.ui;

import com.netgraph.logic.TreeLab;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** Modulo de ARBOLES: BST, AVL, rojinegro y splay (net.datastructures) con recorridos animados. */
public class BinaryTreeView extends BorderPane {

    private TreeLab lab;
    private final ComboBox<TreeLab.Kind> kindBox = Ui.combo(Arrays.asList(TreeLab.Kind.values()));
    private final TextField keyField = new TextField();
    private final TextArea log = Ui.log(170);
    private final Label sizeLabel = new Label();
    private final Label heightLabel = new Label();
    private final Label seqLabel = new Label("");
    private final CanvasPane canvas = new CanvasPane();

    private final Set<Integer> visited = new HashSet<>();
    private Integer active = null;
    private Integer flash = null;
    private Timeline anim;
    private final PauseTransition flashTimer = new PauseTransition(Duration.millis(1100));

    public BinaryTreeView() {
        VBox panel = Ui.sidePanel(310);
        keyField.setPromptText("Clave entera");
        keyField.setOnAction(e -> insert());
        sizeLabel.getStyleClass().add("stat");
        heightLabel.getStyleClass().add("stat");
        seqLabel.setWrapText(true);
        seqLabel.getStyleClass().add("stat");

        FlowPane ops = new FlowPane(8, 8,
                Ui.primary("Insertar", this::insert),
                Ui.button("Eliminar", this::remove),
                Ui.button("Buscar", this::search));
        FlowPane gen = new FlowPane(8, 8,
                Ui.button("10 aleatorios", this::randomKeys),
                Ui.button("Limpiar", this::clearTree));
        FlowPane trav = new FlowPane(8, 8,
                Ui.button("Preorden", () -> traverse("preorden")),
                Ui.button("Inorden", () -> traverse("inorden")),
                Ui.button("Postorden", () -> traverse("postorden")),
                Ui.button("Por niveles", () -> traverse("por niveles")));

        panel.getChildren().addAll(
                Ui.section("Tipo de arbol"), kindBox,
                Ui.section("Clave"), keyField, ops, gen,
                Ui.section("Recorridos (LinkedBinaryTree)"), trav, seqLabel,
                sizeLabel, heightLabel,
                Ui.section("Bitacora"), log);

        kindBox.valueProperty().addListener((o, a, b) -> newTree());
        flashTimer.setOnFinished(e -> {
            flash = null;
            canvas.repaint();
        });
        setLeft(panel);
        setCenter(canvas);
        BorderPane.setMargin(canvas, new Insets(14));
        canvas.setPainter(this::paint);
        newTree();
    }

    private void newTree() {
        stopAnim();
        lab = new TreeLab(kindBox.getValue());
        log.clear();
        log("Arbol nuevo: " + kindBox.getValue().label);
        for (int k : new int[]{50, 30, 70, 20, 40, 60, 80}) lab.insert(k);
        log("Se cargaron 7 claves de ejemplo: 50 30 70 20 40 60 80");
        refresh();
    }

    private Integer readKey() {
        try {
            return Integer.parseInt(keyField.getText().trim());
        } catch (NumberFormatException ex) {
            log("Escribe una clave entera valida");
            return null;
        }
    }

    private void insert() {
        stopAnim();
        Integer k = readKey();
        if (k == null) return;
        if (lab.insert(k)) {
            log("Insertar " + k + "  (altura " + lab.height() + ")");
            flash(k);
        } else {
            log("La clave " + k + " ya existe");
        }
        keyField.clear();
        refresh();
    }

    private void remove() {
        stopAnim();
        Integer k = readKey();
        if (k == null) return;
        log(lab.remove(k) ? "Eliminar " + k : "La clave " + k + " no existe");
        keyField.clear();
        refresh();
    }

    private void search() {
        stopAnim();
        Integer k = readKey();
        if (k == null) return;
        List<Integer> path = lab.searchPath(k);
        log("Buscar " + k + ": camino " + path);
        runSequence(path, () -> {
            boolean found = lab.search(k);       // en el arbol splay esta llamada reorganiza el arbol
            log(found ? "Encontrado: " + k : "No encontrado: " + k);
            if (found) flash(k);
            refresh();
        }, 550);
    }

    private void traverse(String type) {
        stopAnim();
        List<Integer> seq = lab.traversal(type);
        log("Recorrido " + type + ": " + seq);
        seqLabel.setText(type + ": " + seq);
        runSequence(seq, null, 450);
    }

    private void randomKeys() {
        stopAnim();
        Random rnd = new Random();
        int added = 0;
        while (added < 10) {
            if (lab.insert(1 + rnd.nextInt(99))) added++;
        }
        log("Se agregaron 10 claves aleatorias");
        refresh();
    }

    private void clearTree() {
        stopAnim();
        lab.clear();
        log("Arbol vacio");
        refresh();
    }

    private void flash(int key) {
        flash = key;
        flashTimer.playFromStart();
    }

    /** Resalta las claves de la lista una por una. */
    private void runSequence(List<Integer> seq, Runnable onEnd, double ms) {
        visited.clear();
        active = null;
        anim = new Timeline();
        for (int i = 0; i < seq.size(); i++) {
            final int key = seq.get(i);
            anim.getKeyFrames().add(new KeyFrame(Duration.millis(ms * (i + 1)), e -> {
                if (active != null) visited.add(active);
                active = key;
                canvas.repaint();
            }));
        }
        anim.getKeyFrames().add(new KeyFrame(Duration.millis(ms * (seq.size() + 1)), e -> {
            if (active != null) visited.add(active);
            active = null;
            canvas.repaint();
            if (onEnd != null) onEnd.run();
        }));
        anim.play();
    }

    private void stopAnim() {
        if (anim != null) anim.stop();
        visited.clear();
        active = null;
        seqLabel.setText("");
    }

    private void log(String s) { log.appendText(s + "\n"); }

    private void refresh() {
        sizeLabel.setText("Nodos: " + lab.size());
        heightLabel.setText("Altura: " + lab.height());
        canvas.repaint();
    }

    // ------------------------------------------------------------------ dibujo

    private void paint(GraphicsContext g) {
        double w = canvas.getWidth(), h = canvas.getHeight();
        g.setFill(Theme.PANEL);
        g.fillRoundRect(0, 0, w, h, 16, 16);
        Draw.text(g, lab.kind().label, w / 2, 28, Theme.MUTED, 14, FontWeight.BOLD);

        TreeLab.Node root = lab.snapshot();
        if (root == null) {
            Draw.text(g, "Arbol vacio", w / 2, h / 2, Theme.MUTED, 18, FontWeight.NORMAL);
            return;
        }
        Map<TreeLab.Node, double[]> pos = new HashMap<>();
        int[] counter = {0};
        int[] maxDepth = {0};
        layout(root, 0, pos, counter, maxDepth);
        int n = counter[0];
        double dx = Math.min(70, (w - 80) / Math.max(1, n - 1));
        double dy = Math.min(84, (h - 120) / Math.max(1, maxDepth[0]));
        double x0 = (w - dx * (n - 1)) / 2;
        double r = Math.max(11, Math.min(21, dx / 2 - 2));

        // aristas
        g.setStroke(Theme.BORDER);
        g.setLineWidth(2);
        for (Map.Entry<TreeLab.Node, double[]> en : pos.entrySet()) {
            TreeLab.Node nd = en.getKey();
            double[] p = en.getValue();
            for (TreeLab.Node c : new TreeLab.Node[]{nd.left, nd.right}) {
                if (c == null) continue;
                double[] q = pos.get(c);
                g.strokeLine(x0 + p[0] * dx, 64 + p[1] * dy, x0 + q[0] * dx, 64 + q[1] * dy);
            }
        }
        // nodos
        boolean rb = lab.kind() == TreeLab.Kind.RB;
        for (Map.Entry<TreeLab.Node, double[]> en : pos.entrySet()) {
            TreeLab.Node nd = en.getKey();
            double cx = x0 + en.getValue()[0] * dx, cy = 64 + en.getValue()[1] * dy;
            Color fill = rb ? (nd.red ? Theme.RED : Color.web("#05081a")) : Theme.NODE;
            Color border = rb ? (nd.red ? Color.web("#ffb3bc") : Theme.BORDER) : Theme.BLUE;
            Color txt = Theme.TEXT;
            if (visited.contains(nd.key)) { fill = Theme.ACCENT; border = Theme.ACCENT; txt = Theme.DARK; }
            if (active != null && active == nd.key) { fill = Theme.ORANGE; border = Theme.ORANGE; txt = Theme.DARK; }
            if (flash != null && flash == nd.key) { fill = Theme.GREEN; border = Theme.GREEN; txt = Theme.DARK; }
            g.setFill(fill);
            g.fillOval(cx - r, cy - r, 2 * r, 2 * r);
            g.setStroke(border);
            g.setLineWidth(2.5);
            g.strokeOval(cx - r, cy - r, 2 * r, 2 * r);
            Draw.text(g, String.valueOf(nd.key), cx, cy, txt, r > 15 ? 14 : 11, FontWeight.BOLD);
        }
        if (rb)
            Draw.text(g, "rojo / negro", w - 70, h - 18, Theme.MUTED, 12, FontWeight.NORMAL);
    }

    /** x = posicion en el recorrido inorden, y = profundidad. */
    private void layout(TreeLab.Node n, int depth, Map<TreeLab.Node, double[]> pos, int[] counter, int[] maxDepth) {
        if (n == null) return;
        layout(n.left, depth + 1, pos, counter, maxDepth);
        pos.put(n, new double[]{counter[0]++, depth});
        maxDepth[0] = Math.max(maxDepth[0], depth);
        layout(n.right, depth + 1, pos, counter, maxDepth);
    }
}
