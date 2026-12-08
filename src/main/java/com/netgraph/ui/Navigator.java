package com.netgraph.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import java.util.EnumMap;
import java.util.Map;

/** Barra superior + area de contenido. Centraliza la navegacion entre pantallas. */
public class Navigator {

    private final BorderPane root = new BorderPane();
    private final Label crumb = new Label();
    private final Button homeBtn = new Button("Inicio");
    private Button paletteBtn;
    private final Map<AppModule, Button> navButtons = new EnumMap<>(AppModule.class);

    public Navigator() {
        root.getStyleClass().add("app-root");
        root.setTop(buildTopBar());
    }

    public BorderPane root() { return root; }

    private Node buildTopBar() {
        Label brand = new Label("NetGraph");
        brand.getStyleClass().add("brand");
        HBox left = new HBox(10, Theme.logo(34), brand);
        left.setAlignment(Pos.CENTER_LEFT);
        left.setOnMouseClicked(e -> goHome());
        left.getStyleClass().add("clickable");

        crumb.getStyleClass().add("crumb");

        homeBtn.getStyleClass().add("nav-btn");
        homeBtn.setOnAction(e -> goHome());

        HBox modules = new HBox(6);
        modules.setAlignment(Pos.CENTER_RIGHT);
        modules.getChildren().add(homeBtn);
        for (AppModule m : AppModule.values()) {
            Button b = new Button(m.title);
            b.getStyleClass().add("nav-btn");
            b.setOnAction(e -> open(m));
            navButtons.put(m, b);
            modules.getChildren().add(b);
        }

        Button paletteBtn = new Button("Paleta");
        paletteBtn.getStyleClass().add("nav-btn");
        paletteBtn.setOnAction(e -> openPalette());
        modules.getChildren().add(paletteBtn);
        this.paletteBtn = paletteBtn;

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox bar = new HBox(16, left, crumb, spacer, modules);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 18, 10, 18));
        bar.getStyleClass().add("top-bar");
        return bar;
    }

    public void goHome() {
        root.setCenter(new HomeView(this));
        crumb.setText("");
        setActive(null);
    }

    public void open(AppModule module) {
        root.setCenter(module.createView());
        crumb.setText("/  " + module.title);
        setActive(module);
    }

    public void openPalette() {
        root.setCenter(new PaletteView());
        crumb.setText("/  Paleta de colores");
        setActive(null);
        homeBtn.getStyleClass().remove("active");
        paletteBtn.getStyleClass().add("active");
    }

    private void setActive(AppModule active) {
        if (paletteBtn != null) paletteBtn.getStyleClass().remove("active");
        homeBtn.getStyleClass().remove("active");
        if (active == null) homeBtn.getStyleClass().add("active");
        for (Map.Entry<AppModule, Button> en : navButtons.entrySet()) {
            en.getValue().getStyleClass().remove("active");
            if (en.getKey() == active) en.getValue().getStyleClass().add("active");
        }
    }
}
