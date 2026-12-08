package com.netgraph.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Pantalla de inicio: presentacion y tarjetas de acceso a cada modulo. */
public class HomeView extends VBox {

    public HomeView(Navigator nav) {
        super(26);
        setAlignment(Pos.TOP_CENTER);
        setPadding(new Insets(34, 40, 30, 40));
        getStyleClass().add("home");

        Label title = new Label("NetGraph");
        title.getStyleClass().add("hero-title");
        Label sub = new Label("Aprende estructuras de datos y algoritmos viendolos funcionar");
        sub.getStyleClass().add("hero-sub");
        VBox hero = new VBox(6, Theme.logo(110), title, sub);
        hero.setAlignment(Pos.CENTER);

        FlowPane cards = new FlowPane(22, 22);
        cards.setAlignment(Pos.CENTER);
        cards.setPrefWrapLength(1000);
        for (AppModule m : AppModule.values()) cards.getChildren().add(card(nav, m));

        Label foot = new Label("Libreria: Data Structures and Algorithms in Java, 6th Ed. (Goodrich, Tamassia, Goldwasser)"
                + "   |   JavaFX + Maven");
        foot.getStyleClass().add("muted");

        Region grow = new Region();
        VBox.setVgrow(grow, Priority.ALWAYS);
        getChildren().addAll(hero, cards, grow, foot);
    }

    private Node card(Navigator nav, AppModule m) {
        StackPane iconBox = new StackPane(m.createIcon());
        iconBox.setPrefSize(120, 84);
        iconBox.setMinSize(120, 84);
        iconBox.getStyleClass().add("card-icon");

        Label t = new Label(m.title);
        t.getStyleClass().add("card-title");
        Label d = new Label(m.description);
        d.setWrapText(true);
        d.getStyleClass().add("card-desc");

        VBox card = new VBox(12, iconBox, t, d);
        card.setPrefWidth(250);
        card.setMinHeight(230);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("card");
        card.setStyle("-fx-border-color: " + toWeb(m.color) + ";");
        card.setOnMouseClicked(e -> nav.open(m));
        return card;
    }

    private static String toWeb(javafx.scene.paint.Color c) {
        return String.format("#%02x%02x%02x",
                (int) Math.round(c.getRed() * 255), (int) Math.round(c.getGreen() * 255), (int) Math.round(c.getBlue() * 255));
    }
}
