package com.netgraph.ui;

import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/** Utilidades de dibujo sobre GraphicsContext. */
public final class Draw {

    private Draw() { }

    /** Linea con punta de flecha que termina en (x2, y2). */
    public static void arrow(GraphicsContext g, double x1, double y1, double x2, double y2, double head) {
        g.strokeLine(x1, y1, x2, y2);
        arrowHead(g, x1, y1, x2, y2, head);
    }

    public static void arrowHead(GraphicsContext g, double x1, double y1, double x2, double y2, double head) {
        double ang = Math.atan2(y2 - y1, x2 - x1);
        double a1 = ang + Math.toRadians(150);
        double a2 = ang - Math.toRadians(150);
        g.fillPolygon(
                new double[]{x2, x2 + head * Math.cos(a1), x2 + head * Math.cos(a2)},
                new double[]{y2, y2 + head * Math.sin(a1), y2 + head * Math.sin(a2)},
                3);
    }

    /** Texto centrado en (x, y). */
    public static void text(GraphicsContext g, String s, double x, double y, Color c, double size, FontWeight w) {
        g.setFill(c);
        g.setFont(Theme.font(w, size));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.fillText(s, x, y);
    }

    public static String clip(String s, int max) {
        return s.length() <= max ? s : s.substring(0, Math.max(1, max - 1)) + "~";
    }
}
