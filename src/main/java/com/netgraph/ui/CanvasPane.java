package com.netgraph.ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;

import java.util.function.Consumer;

/** Panel que mantiene un Canvas del mismo tamano y lo redibuja al cambiar de tamano. */
public class CanvasPane extends Pane {

    private final Canvas canvas = new Canvas();
    private Consumer<GraphicsContext> painter = g -> { };

    public CanvasPane() {
        setMinSize(0, 0);
        getChildren().add(canvas);
        getStyleClass().add("canvas-pane");
    }

    public Canvas canvas() { return canvas; }

    public void setPainter(Consumer<GraphicsContext> painter) {
        this.painter = painter;
        repaint();
    }

    @Override
    protected void layoutChildren() {
        canvas.setWidth(Math.max(0, getWidth()));
        canvas.setHeight(Math.max(0, getHeight()));
        repaint();
    }

    public void repaint() {
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        if (canvas.getWidth() > 0 && canvas.getHeight() > 0) painter.accept(g);
    }
}
