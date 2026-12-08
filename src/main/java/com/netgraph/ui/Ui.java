package com.netgraph.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

import java.util.Collection;

/** Fabricas de controles con el estilo de NetGraph. */
public final class Ui {

    private Ui() { }

    public static Button button(String text, Runnable action) {
        Button b = new Button(text);
        b.getStyleClass().add("action-btn");
        b.setOnAction(e -> action.run());
        return b;
    }

    public static Button primary(String text, Runnable action) {
        Button b = new Button(text);
        b.getStyleClass().add("primary-btn");
        b.setOnAction(e -> action.run());
        return b;
    }

    public static Label section(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("section");
        return l;
    }

    public static Label muted(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("muted");
        l.setWrapText(true);
        return l;
    }

    public static <T> ComboBox<T> combo(Collection<T> items) {
        ComboBox<T> c = new ComboBox<>();
        c.getItems().addAll(items);
        c.setMaxWidth(Double.MAX_VALUE);
        if (!items.isEmpty()) c.getSelectionModel().selectFirst();
        return c;
    }

    public static TextArea log(double height) {
        TextArea t = new TextArea();
        t.setEditable(false);
        t.setWrapText(true);
        t.setPrefHeight(height);
        t.getStyleClass().add("log");
        return t;
    }

    public static VBox sidePanel(double width) {
        VBox p = new VBox(10);
        p.setPadding(new Insets(16));
        p.setPrefWidth(width);
        p.setMinWidth(width);
        p.setMaxWidth(width);
        p.getStyleClass().add("side-panel");
        return p;
    }
}
