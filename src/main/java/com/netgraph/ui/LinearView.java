package com.netgraph.ui;

import com.netgraph.logic.LinearStructure;
import javafx.animation.PauseTransition;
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
import java.util.List;

/** Modulo de estructuras LINEALES: pilas, colas y listas de net.datastructures. */
public class LinearView extends BorderPane {

    private LinearStructure structure;
    private final ComboBox<LinearStructure.Kind> kindBox =
            Ui.combo(Arrays.asList(LinearStructure.Kind.values()));
    private final FlowPane opsPane = new FlowPane(8, 8);
    private final TextField valueField = new TextField();
    private final TextArea log = Ui.log(200);
    private final Label sizeLabel = new Label();
    private final Label complexityLabel = Ui.muted("");
    private final CanvasPane canvas = new CanvasPane();
    private int highlight = -1;
    private final PauseTransition clearHighlight = new PauseTransition(Duration.millis(1000));

    public LinearView() {
        VBox panel = Ui.sidePanel(310);
        valueField.setPromptText("Valor (texto o numero)");
        valueField.setOnAction(e -> {
            // Enter = primera operacion que recibe valor
            for (LinearStructure.Op op : structure.operations())
                if (op.needsValue) { run(op); break; }
        });
        sizeLabel.getStyleClass().add("stat");

        panel.getChildren().addAll(
                Ui.section("Estructura"), kindBox,
                complexityLabel,
                Ui.section("Valor"), valueField,
                Ui.section("Operaciones"), opsPane,
                sizeLabel,
                Ui.section("Bitacora"), log,
                Ui.button("Limpiar (nueva estructura)", this::reset));

        kindBox.valueProperty().addListener((obs, o, n) -> reset());
        clearHighlight.setOnFinished(e -> {
            highlight = -1;
            canvas.repaint();
        });

        setLeft(panel);
        setCenter(canvas);
        BorderPane.setMargin(canvas, new Insets(14));
        canvas.setPainter(this::paint);
        reset();
    }

    private void reset() {
        structure = new LinearStructure(kindBox.getValue());
        highlight = -1;
        log.clear();
        log("Nueva estructura: " + kindBox.getValue().label);
        complexityLabel.setText("Complejidad: " + structure.complexity());
        opsPane.getChildren().clear();
        for (LinearStructure.Op op : structure.operations()) {
            opsPane.getChildren().add(Ui.button(op.name, () -> run(op)));
        }
        valueField.clear();
        refresh();
    }

    private void run(LinearStructure.Op op) {
        List<String> before = structure.items();
        String msg = structure.execute(op, valueField.getText());
        List<String> after = structure.items();
        highlight = -1;
        switch (op.name) {
            case "push": case "addFirst":
                if (after.size() > before.size()) highlight = 0;
                break;
            case "enqueue": case "addLast":
                if (after.size() > before.size()) highlight = after.size() - 1;
                break;
            case "top": case "first":
                if (!after.isEmpty()) highlight = 0;
                break;
            case "last": case "rotate":
                if (!after.isEmpty()) highlight = after.size() - 1;
                break;
            default:
                break;
        }
        if (op.needsValue && after.size() > before.size()) valueField.clear();
        log(msg);
        refresh();
        valueField.requestFocus();
        if (highlight >= 0) clearHighlight.playFromStart();
    }

    private void log(String s) {
        log.appendText(s + "\n");
    }

    private void refresh() {
        sizeLabel.setText("Elementos: " + structure.items().size());
        canvas.repaint();
    }

    // ------------------------------------------------------------------ dibujo

    private void paint(GraphicsContext g) {
        double w = canvas.getWidth(), h = canvas.getHeight();
        g.setFill(Theme.PANEL);
        g.fillRoundRect(0, 0, w, h, 16, 16);
        List<String> items = structure.items();
        LinearStructure.Layout layout = structure.kind().layout;

        Draw.text(g, structure.kind().label, w / 2, 28, Theme.MUTED, 14, FontWeight.BOLD);
        if (items.isEmpty() && layout != LinearStructure.Layout.VERTICAL) {
            Draw.text(g, "Estructura vacia", w / 2, h / 2, Theme.MUTED, 18, FontWeight.NORMAL);
            return;
        }
        if (layout == LinearStructure.Layout.VERTICAL) paintStack(g, items, w, h);
        else paintHorizontal(g, items, layout, w, h);
    }

    private void box(GraphicsContext g, double x, double y, double bw, double bh, String text, boolean hl) {
        g.setFill(hl ? Theme.ORANGE : Theme.NODE);
        g.fillRoundRect(x, y, bw, bh, 12, 12);
        g.setStroke(hl ? Theme.ORANGE : Theme.ACCENT);
        g.setLineWidth(2);
        g.strokeRoundRect(x, y, bw, bh, 12, 12);
        Draw.text(g, Draw.clip(text, Math.max(3, (int) (bw / 9))), x + bw / 2, y + bh / 2,
                hl ? Theme.DARK : Theme.TEXT, 15, FontWeight.BOLD);
    }

    private void paintStack(GraphicsContext g, List<String> items, double w, double h) {
        int cap = structure.kind() == LinearStructure.Kind.PILA_ARREGLO ? LinearStructure.ARRAY_CAPACITY : 0;
        double bw = Math.min(220, w - 160), bh = 40, gap = 6;
        int slots = Math.max(cap, items.size());
        double maxStack = h - 120;
        if (slots * (bh + gap) > maxStack) bh = Math.max(14, maxStack / slots - gap);
        double x = (w - bw) / 2;
        double baseY = h - 60;
        // base
        g.setStroke(Theme.MUTED);
        g.setLineWidth(3);
        g.strokeLine(x - 20, baseY + 6, x + bw + 20, baseY + 6);
        // casillas libres de la pila con arreglo
        g.setLineDashes(6, 6);
        g.setStroke(Theme.BORDER);
        g.setLineWidth(1.5);
        for (int i = items.size(); i < cap; i++) {
            double y = baseY - (i + 1) * (bh + gap) + gap;
            g.strokeRoundRect(x, y, bw, bh, 12, 12);
        }
        g.setLineDashes((double[]) null);
        for (int i = 0; i < items.size(); i++) {
            int level = items.size() - 1 - i;                 // i = 0 es el tope
            double y = baseY - (level + 1) * (bh + gap) + gap;
            box(g, x, y, bw, bh, items.get(i), i == highlight);
            if (i == 0) {
                g.setStroke(Theme.ACCENT);
                g.setFill(Theme.ACCENT);
                g.setLineWidth(2);
                Draw.arrow(g, x + bw + 70, y + bh / 2, x + bw + 8, y + bh / 2, 10);
                Draw.text(g, "top", x + bw + 90, y + bh / 2, Theme.ACCENT, 14, FontWeight.BOLD);
            }
        }
        if (items.isEmpty())
            Draw.text(g, "Pila vacia", w / 2, baseY - 30, Theme.MUTED, 18, FontWeight.NORMAL);
        if (cap > 0)
            Draw.text(g, "capacidad " + cap + "  (push en pila llena = desbordamiento)", w / 2, h - 22,
                    Theme.MUTED, 12, FontWeight.NORMAL);
    }

    private void paintHorizontal(GraphicsContext g, List<String> items, LinearStructure.Layout layout,
                                 double w, double h) {
        int n = items.size();
        double gap = 40;
        double bw = Math.min(96, (w - 80 - (n - 1) * gap) / n);
        bw = Math.max(30, bw);
        double bh = 52;
        double total = n * bw + (n - 1) * gap;
        double x0 = Math.max(44, (w - total) / 2);
        double y = h / 2 - bh / 2;
        boolean doubly = layout == LinearStructure.Layout.HORIZONTAL_DOUBLE;
        boolean circular = layout == LinearStructure.Layout.HORIZONTAL_CIRCULAR;
        LinearStructure.Kind k = structure.kind();
        boolean queue = k == LinearStructure.Kind.COLA_ENLAZADA || k == LinearStructure.Kind.COLA_ARREGLO
                || k == LinearStructure.Kind.COLA_CIRCULAR;
        String headName = queue ? "front" : "head";
        String tailName = queue ? "rear" : "tail";

        for (int i = 0; i < n; i++) {
            double x = x0 + i * (bw + gap);
            box(g, x, y, bw, bh, items.get(i), i == highlight);
            if (i < n - 1) {
                g.setStroke(Theme.MUTED);
                g.setFill(Theme.MUTED);
                g.setLineWidth(2);
                double yy = doubly ? y + bh / 2 - 6 : y + bh / 2;
                Draw.arrow(g, x + bw + 2, yy, x + bw + gap - 2, yy, 9);
                if (doubly) Draw.arrow(g, x + bw + gap - 2, yy + 12, x + bw + 2, yy + 12, 9);
            }
        }
        // etiquetas de extremos
        double xFirst = x0, xLast = x0 + (n - 1) * (bw + gap);
        Draw.text(g, headName, xFirst + bw / 2, y - 26, Theme.ACCENT, 14, FontWeight.BOLD);
        g.setStroke(Theme.ACCENT);
        g.setFill(Theme.ACCENT);
        g.setLineWidth(2);
        Draw.arrow(g, xFirst + bw / 2, y - 16, xFirst + bw / 2, y - 3, 8);
        Draw.text(g, tailName, xLast + bw / 2, y + bh + 40, Theme.ORANGE, 14, FontWeight.BOLD);
        g.setStroke(Theme.ORANGE);
        g.setFill(Theme.ORANGE);
        Draw.arrow(g, xLast + bw / 2, y + bh + 28, xLast + bw / 2, y + bh + 3, 8);
        if (circular) {
            // flecha que regresa del ultimo al primero
            double yb = y + bh + 62;
            g.setStroke(Theme.MUTED);
            g.setFill(Theme.MUTED);
            g.setLineWidth(2);
            if (n == 1) {
                Draw.text(g, "(apunta a si mismo)", xFirst + bw / 2, yb - 4, Theme.MUTED, 12, FontWeight.NORMAL);
            } else {
                double xl = xLast + bw - 12, xf = xFirst + 12;
                double ytop = y + bh;
                g.strokeLine(xl, ytop + 2, xl, yb + 16);
                g.strokeLine(xl, yb + 16, xf, yb + 16);
                Draw.arrow(g, xf, yb + 16, xf, ytop + 3, 9);
            }
        } else {
            Color c = Theme.MUTED;
            Draw.text(g, "null", xLast + bw + gap / 2 + 14, y + bh / 2, c, 13, FontWeight.NORMAL);
            if (doubly) Draw.text(g, "null", xFirst - 22, y + bh / 2, c, 13, FontWeight.NORMAL);
        }
    }
}
