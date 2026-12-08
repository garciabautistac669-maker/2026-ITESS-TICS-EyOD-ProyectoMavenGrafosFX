package com.netgraph.ui;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;

/** Iconos dibujados con formas (no dependen de fuentes ni de imagenes). Tamano ~ 96 x 64. */
public final class IconFactory {

    private IconFactory() { }

    public static Node linear(Color c) {
        Group g = new Group();
        for (int i = 0; i < 3; i++) {
            Rectangle r = new Rectangle(i * 34, 18, 24, 28);
            r.setArcWidth(8);
            r.setArcHeight(8);
            r.setFill(Color.TRANSPARENT);
            r.setStroke(c);
            r.setStrokeWidth(3);
            g.getChildren().add(r);
            if (i < 2) {
                Line l = new Line(i * 34 + 25, 32, i * 34 + 33, 32);
                l.setStroke(c);
                l.setStrokeWidth(3);
                g.getChildren().add(l);
            }
        }
        return g;
    }

    public static Node tree(Color c) {
        Group g = new Group();
        double[][] n = {{48, 8}, {22, 34}, {74, 34}, {8, 58}, {36, 58}};
        int[][] e = {{0, 1}, {0, 2}, {1, 3}, {1, 4}};
        for (int[] ed : e) {
            Line l = new Line(n[ed[0]][0], n[ed[0]][1], n[ed[1]][0], n[ed[1]][1]);
            l.setStroke(c);
            l.setStrokeWidth(3);
            g.getChildren().add(l);
        }
        for (double[] p : n) {
            Circle ci = new Circle(p[0], p[1], 7);
            ci.setFill(Theme.BG);
            ci.setStroke(c);
            ci.setStrokeWidth(3);
            g.getChildren().add(ci);
        }
        return g;
    }

    public static Node graph(Color c) {
        Group g = new Group();
        double[][] n = {{12, 14}, {80, 10}, {46, 58}, {86, 52}};
        int[][] e = {{0, 1}, {0, 2}, {1, 2}, {1, 3}, {2, 3}};
        for (int[] ed : e) {
            Line l = new Line(n[ed[0]][0], n[ed[0]][1], n[ed[1]][0], n[ed[1]][1]);
            l.setStroke(c);
            l.setStrokeWidth(3);
            g.getChildren().add(l);
        }
        for (double[] p : n) {
            Circle ci = new Circle(p[0], p[1], 8);
            ci.setFill(Theme.BG);
            ci.setStroke(c);
            ci.setStrokeWidth(3);
            g.getChildren().add(ci);
        }
        return g;
    }

    public static Node sort(Color c) {
        Group g = new Group();
        double[] h = {20, 42, 30, 56, 12, 48};
        for (int i = 0; i < h.length; i++) {
            Rectangle r = new Rectangle(i * 15, 60 - h[i], 10, h[i]);
            r.setArcWidth(4);
            r.setArcHeight(4);
            r.setFill(c);
            g.getChildren().add(r);
        }
        return g;
    }
}
