package com.netgraph;

import com.netgraph.ui.Navigator;
import com.netgraph.ui.Theme;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

/** NetGraph: pantalla de inicio (splash) y ventana principal. */
public class App extends Application {

    public static final String TITLE = "NetGraph";

    @Override
    public void start(Stage stage) {
        Stage splash = new Stage(StageStyle.UNDECORATED);
        splash.getIcons().add(Theme.logoImage());
        splash.setTitle(TITLE);

        Label name = new Label(TITLE);
        name.getStyleClass().add("splash-title");
        Label sub = new Label("Estructuras de datos y algoritmos");
        sub.getStyleClass().add("splash-sub");
        ProgressBar bar = new ProgressBar(0);
        bar.setPrefWidth(280);
        Label loading = new Label("Cargando modulos...");
        loading.getStyleClass().add("muted");

        VBox box = new VBox(14, Theme.logo(150), name, sub, bar, loading);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("splash");
        Scene sc = new Scene(box, 480, 400);
        sc.getStylesheets().add(Theme.css());
        splash.setScene(sc);
        splash.centerOnScreen();
        splash.show();

        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(bar.progressProperty(), 0)),
                new KeyFrame(Duration.seconds(2.4), new KeyValue(bar.progressProperty(), 1)));
        t.setOnFinished(e -> {
            openMain(stage);
            splash.close();
        });
        t.play();
    }

    private void openMain(Stage stage) {
        Navigator nav = new Navigator();
        Scene scene = new Scene(nav.root(), 1200, 780);
        scene.getStylesheets().add(Theme.css());
        stage.setTitle(TITLE);
        stage.getIcons().add(Theme.logoImage());
        stage.setMinWidth(1000);
        stage.setMinHeight(660);
        stage.setScene(scene);
        nav.goHome();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
