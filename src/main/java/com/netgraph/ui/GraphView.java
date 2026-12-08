package com.netgraph.ui;

import com.netgraph.logic.GraphLab;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Modulo de GRAFOS: editor sobre un canvas + algoritmos de net.datastructures.GraphAlgorithms. */
public class GraphView extends BorderPane {

    private enum Mode { VERTEX, EDGE, MOVE, DELETE }

    private static final double R = 21;

    private final GraphLab lab = new GraphLab(false);
    private final Map<String, double[]> pos = new LinkedHashMap<>();
    private Mode mode = Mode.VERTEX;
    private String selected;      // primer vertice al crear una arista
    private String dragging;

    private final CanvasPane canvas = new CanvasPane();
    private final CheckBox directedBox = new CheckBox("Grafo dirigido");
    private final TextField weightField = new TextField("1");
    private final ComboBox<GraphLab.Algorithm> algBox = Ui.combo(Arrays.asList(GraphLab.Algorithm.values()));
    private final ComboBox<String> srcBox = new ComboBox<>();
    private final ComboBox<String> dstBox = new ComboBox<>();
    private final TextArea log = Ui.log(150);
    private final Label stats = new Label();
    private final Label hint = Ui.muted("");

    // resultado animado
    private GraphLab.Result result;
    private final Set<String> shown = new HashSet<>();
    private boolean showEdges;
    private Timeline anim;

    public GraphView() {
        VBox panel = Ui.sidePanel(320);

        ToggleGroup tg = new ToggleGroup();
        FlowPane modes = new FlowPane(8, 8,
                modeButton(tg, "Vertice", Mode.VERTEX, true),
                modeButton(tg, "Arista", Mode.EDGE, false),
                modeButton(tg, "Mover", Mode.MOVE, false),
                modeButton(tg, "Borrar", Mode.DELETE, false));
        weightField.setPrefWidth(70);
        FlowPane weightRow = new FlowPane(8, 8, new Label("Peso de la arista:"), weightField);
        directedBox.setOnAction(e -> {
            stopAnim();
            lab.setDirected(directedBox.isSelected());
            clearResult();
            log(directedBox.isSelected() ? "Grafo dirigido" : "Grafo no dirigido");
            refresh();
        });

        srcBox.setMaxWidth(Double.MAX_VALUE);
        dstBox.setMaxWidth(Double.MAX_VALUE);
        srcBox.setPromptText("Origen");
        dstBox.setPromptText("Destino (opcional)");
        algBox.valueProperty().addListener((o, a, b) -> updateAlgControls());
        stats.getStyleClass().add("stat");

        FlowPane graphBtns = new FlowPane(8, 8,
                Ui.button("Ejemplo", this::loadSample),
                Ui.button("Limpiar grafo", this::clearGraph));
        FlowPane runBtns = new FlowPane(8, 8,
                Ui.primary("Ejecutar", this::runAlgorithm),
                Ui.button("Quitar resultado", () -> { stopAnim(); clearResult(); canvas.repaint(); }));

        panel.getChildren().addAll(
                Ui.section("Editor"), modes, hint, weightRow, directedBox, graphBtns,
                Ui.section("Algoritmo"), algBox, srcBox, dstBox, runBtns,
                stats,
                Ui.section("Resultado"), log);

        setLeft(panel);
        setCenter(canvas);
        BorderPane.setMargin(canvas, new Insets(14));
        canvas.setPainter(this::paint);
        canvas.canvas().setOnMousePressed(this::pressed);
        canvas.canvas().setOnMouseDragged(this::dragged);
        canvas.canvas().setOnMouseReleased(e -> dragging = null);
        updateHint();
        updateAlgControls();
        loadSample();
    }

    private ToggleButton modeButton(ToggleGroup tg, String text, Mode m, boolean on) {
        ToggleButton b = new ToggleButton(text);
        b.setToggleGroup(tg);
        b.setSelected(on);
        b.getStyleClass().add("mode-btn");
        b.setOnAction(e -> {
            mode = m;
            selected = null;
            if (!b.isSelected()) b.setSelected(true);   // siempre hay un modo activo
            updateHint();
            canvas.repaint();
        });
        return b;
    }

    private void updateHint() {
        switch (mode) {
            case VERTEX: hint.setText("Clic en el lienzo vacio para crear un vertice."); break;
            case EDGE:   hint.setText("Clic en un vertice y luego en otro para unirlos con el peso indicado."); break;
            case MOVE:   hint.setText("Arrastra los vertices para acomodarlos."); break;
            default:     hint.setText("Clic en un vertice o una arista para eliminarlo."); break;
        }
    }

    private void updateAlgControls() {
        GraphLab.Algorithm a = algBox.getValue();
        srcBox.setDisable(a == null || a.noSource);
        dstBox.setDisable(a == null || !a.usesDestination);
    }

    // ------------------------------------------------------------------ edicion

    private String vertexAt(double x, double y) {
        String hit = null;
        for (Map.Entry<String, double[]> en : pos.entrySet()) {
            double dx = x - en.getValue()[0], dy = y - en.getValue()[1];
            if (dx * dx + dy * dy <= R * R) hit = en.getKey();
        }
        return hit;
    }

    private void pressed(MouseEvent e) {
        double x = e.getX(), y = e.getY();
        String v = vertexAt(x, y);
        switch (mode) {
            case VERTEX:
                if (v == null) addVertexAt(x, y);
                else dragging = v;
                break;
            case EDGE:
                if (v == null) { selected = null; break; }
                if (selected == null) {
                    selected = v;
                } else if (!selected.equals(v)) {
                    addEdge(selected, v);
                    selected = null;
                }
                break;
            case MOVE:
                dragging = v;
                break;
            case DELETE:
            default:
                if (v != null) {
                    stopAnim();
                    lab.removeVertex(v);
                    pos.remove(v);
                    log("Vertice " + v + " eliminado");
                    clearResult();
                } else {
                    deleteEdgeNear(x, y);
                }
                refresh();
                return;
        }
        canvas.repaint();
    }

    private void dragged(MouseEvent e) {
        if (dragging == null) return;
        double[] p = pos.get(dragging);
        if (p == null) return;
        p[0] = Math.max(R, Math.min(canvas.getWidth() - R, e.getX()));
        p[1] = Math.max(R, Math.min(canvas.getHeight() - R, e.getY()));
        canvas.repaint();
    }

    private String nextLabel() {
        for (int i = 0; ; i++) {
            String l = String.valueOf((char) ('A' + i % 26)) + (i >= 26 ? String.valueOf(i / 26) : "");
            if (!lab.hasVertex(l)) return l;
        }
    }

    private void addVertexAt(double x, double y) {
        stopAnim();
        clearResult();
        String l = nextLabel();
        lab.addVertex(l);
        pos.put(l, new double[]{x, y});
        log("Vertice " + l + " agregado");
        refresh();
    }

    private int readWeight() {
        try {
            int w = Integer.parseInt(weightField.getText().trim());
            return w;
        } catch (NumberFormatException ex) {
            return 1;
        }
    }

    private void addEdge(String u, String v) {
        stopAnim();
        clearResult();
        int w = readWeight();
        lab.addEdge(u, v, w);
        log("Arista " + u + (lab.isDirected() ? " -> " : " - ") + v + " (peso " + w + ")");
        refresh();
    }

    private void deleteEdgeNear(double x, double y) {
        for (String[] e : lab.edgeList()) {
            double[] a = pos.get(e[0]), b = pos.get(e[1]);
            if (a == null || b == null) continue;
            if (distToSegment(x, y, a[0], a[1], b[0], b[1]) < 7) {
                stopAnim();
                lab.removeEdge(e[0], e[1]);
                clearResult();
                log("Arista " + e[0] + (lab.isDirected() ? " -> " : " - ") + e[1] + " eliminada");
                return;
            }
        }
    }

    private static double distToSegment(double px, double py, double x1, double y1, double x2, double y2) {
        double dx = x2 - x1, dy = y2 - y1;
        double len2 = dx * dx + dy * dy;
        double t = len2 == 0 ? 0 : Math.max(0, Math.min(1, ((px - x1) * dx + (py - y1) * dy) / len2));
        double cx = x1 + t * dx, cy = y1 + t * dy;
        return Math.hypot(px - cx, py - cy);
    }

    private void clearGraph() {
        stopAnim();
        lab.clear();
        pos.clear();
        clearResult();
        log("Grafo vacio");
        refresh();
    }

    private void loadSample() {
        stopAnim();
        lab.clear();
        pos.clear();
        clearResult();
        double w = canvas.getWidth() > 100 ? canvas.getWidth() : 760;
        double h = canvas.getHeight() > 100 ? canvas.getHeight() : 560;
        String[] names = {"A", "B", "C", "D", "E", "F", "G"};
        double[][] rel = {{0.12, 0.50}, {0.32, 0.18}, {0.32, 0.82}, {0.55, 0.50}, {0.75, 0.18}, {0.75, 0.82}, {0.92, 0.50}};
        for (int i = 0; i < names.length; i++) {
            lab.addVertex(names[i]);
            pos.put(names[i], new double[]{rel[i][0] * w, rel[i][1] * h});
        }
        String[][] es = {{"A", "B", "4"}, {"A", "C", "2"}, {"B", "C", "1"}, {"B", "D", "5"}, {"C", "D", "8"},
                {"D", "E", "3"}, {"D", "F", "6"}, {"E", "G", "4"}, {"F", "G", "2"}, {"E", "F", "7"}};
        for (String[] e : es) lab.addEdge(e[0], e[1], Integer.parseInt(e[2]));
        log("Grafo de ejemplo cargado (" + lab.numVertices() + " vertices, " + lab.numEdges() + " aristas)");
        refresh();
    }

    private void refresh() {
        List<String> names = lab.vertexNames();
        String s = srcBox.getValue(), d = dstBox.getValue();
        srcBox.getItems().setAll(names);
        dstBox.getItems().setAll(names);
        if (s != null && names.contains(s)) srcBox.setValue(s);
        else if (!names.isEmpty()) srcBox.setValue(names.get(0));
        if (d != null && names.contains(d)) dstBox.setValue(d);
        else dstBox.setValue(null);
        stats.setText("Vertices: " + lab.numVertices() + "    Aristas: " + lab.numEdges());
        canvas.repaint();
    }

    // ------------------------------------------------------------------ algoritmos

    private void runAlgorithm() {
        stopAnim();
        clearResult();
        GraphLab.Algorithm alg = algBox.getValue();
        if (lab.numVertices() == 0) {
            log("Primero crea un grafo");
            return;
        }
        if (!alg.noSource && srcBox.getValue() == null) {
            log("Elige un vertice origen");
            return;
        }
        result = lab.run(alg, srcBox.getValue(), dstBox.getValue());
        log(result.summary);
        anim = new Timeline();
        double step = 550;
        for (int i = 0; i < result.order.size(); i++) {
            final String v = result.order.get(i);
            anim.getKeyFrames().add(new KeyFrame(Duration.millis(step * (i + 1)), e -> {
                shown.add(v);
                canvas.repaint();
            }));
        }
        anim.getKeyFrames().add(new KeyFrame(Duration.millis(step * (result.order.size() + 1)), e -> {
            showEdges = true;
            canvas.repaint();
        }));
        anim.play();
    }

    private void stopAnim() {
        if (anim != null) anim.stop();
    }

    private void clearResult() {
        result = null;
        shown.clear();
        showEdges = false;
    }

    private void log(String s) { log.appendText(s + "\n"); }

    // ------------------------------------------------------------------ dibujo

    private boolean isHighlighted(String u, String v) {
        if (result == null || !showEdges) return false;
        for (GraphLab.EdgeRef r : result.edges) {
            if (r.from.equals(u) && r.to.equals(v)) return true;
            if (!lab.isDirected() && r.from.equals(v) && r.to.equals(u)) return true;
        }
        return false;
    }

    private void paint(GraphicsContext g) {
        double w = canvas.getWidth(), h = canvas.getHeight();
        g.setFill(Theme.PANEL);
        g.fillRoundRect(0, 0, w, h, 16, 16);
        boolean directed = lab.isDirected();

        // aristas
        for (String[] e : lab.edgeList()) {
            double[] a = pos.get(e[0]), b = pos.get(e[1]);
            if (a == null || b == null) continue;
            boolean hl = isHighlighted(e[0], e[1]);
            double dx = b[0] - a[0], dy = b[1] - a[1];
            double len = Math.max(1, Math.hypot(dx, dy));
            double ux = dx / len, uy = dy / len;
            double off = 0;
            if (directed && lab.weight(e[1], e[0]) != null) off = 8;   // par de aristas opuestas
            double nx = -uy * off, ny = ux * off;
            double x1 = a[0] + nx, y1 = a[1] + ny, x2 = b[0] + nx, y2 = b[1] + ny;
            g.setStroke(hl ? Theme.ACCENT : Theme.BORDER);
            g.setFill(hl ? Theme.ACCENT : Theme.BORDER);
            g.setLineWidth(hl ? 4 : 2);
            if (directed) {
                Draw.arrow(g, x1 + ux * R, y1 + uy * R, x2 - ux * (R + 2), y2 - uy * (R + 2), hl ? 13 : 11);
            } else {
                g.strokeLine(x1, y1, x2, y2);
            }
            double mx = (x1 + x2) / 2 - uy * 12, my = (y1 + y2) / 2 + ux * 12;
            if (off != 0) { mx = (x1 + x2) / 2 + nx * 1.2; my = (y1 + y2) / 2 + ny * 1.2; }
            Draw.text(g, e[2], mx, my, hl ? Theme.ACCENT : Theme.ORANGE, 13, FontWeight.BOLD);
        }

        // vertices
        for (Map.Entry<String, double[]> en : pos.entrySet()) {
            String v = en.getKey();
            double cx = en.getValue()[0], cy = en.getValue()[1];
            boolean sel = v.equals(selected);
            boolean vis = shown.contains(v);
            Color fill = vis ? Theme.ACCENT : Theme.NODE;
            Color border = sel ? Theme.ORANGE : (vis ? Theme.ACCENT : Theme.BLUE);
            g.setFill(fill);
            g.fillOval(cx - R, cy - R, 2 * R, 2 * R);
            g.setStroke(border);
            g.setLineWidth(sel ? 4 : 2.5);
            g.strokeOval(cx - R, cy - R, 2 * R, 2 * R);
            Draw.text(g, v, cx, cy, vis ? Theme.DARK : Theme.TEXT, 15, FontWeight.BOLD);
            if (vis && result != null && result.labels.containsKey(v)) {
                Draw.text(g, result.labels.get(v), cx, cy - R - 12, Theme.ORANGE, 14, FontWeight.BOLD);
            }
        }
        if (pos.isEmpty())
            Draw.text(g, "Lienzo vacio: usa el modo Vertice o carga el ejemplo", w / 2, h / 2, Theme.MUTED, 16, FontWeight.NORMAL);
    }
}
