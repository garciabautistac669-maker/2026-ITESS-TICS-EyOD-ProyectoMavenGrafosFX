package com.netgraph.ui;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/** Paleta de 20 colores de NetGraph. Clic en un color = copia su codigo hexadecimal. */
public class PaletteView extends VBox {

    private final Label status = new Label("Haz clic en un color para copiar su codigo");
    private final PauseTransition reset = new PauseTransition(Duration.seconds(2));

    public PaletteView() {
        super(18);
        setPadding(new Insets(28, 40, 24, 40));
        setAlignment(Pos.TOP_CENTER);
        getStyleClass().add("home");

        Label title = new Label("Paleta de colores");
        title.getStyleClass().add("hero-title");
        title.setStyle("-fx-font-size: 32px;");
        status.getStyleClass().add("stat");
        reset.setOnFinished(e -> status.setText("Haz clic en un color para copiar su codigo"));

        FlowPane grid = new FlowPane(16, 16);
        grid.setAlignment(Pos.CENTER);
        grid.setPrefWrapLength(1000);
        for (Theme.Swatch s : Theme.PALETTE) grid.getChildren().add(swatch(s));

        getChildren().addAll(title, Ui.muted("20 colores distintos usados en la interfaz, los graficos y los dibujos."),
                grid, status);
    }

    private VBox swatch(Theme.Swatch s) {
        StackPane color = new StackPane();
        color.setPrefSize(150, 70);
        color.setMinSize(150, 70);
        color.setStyle("-fx-background-color: " + s.hex() + "; -fx-background-radius: 10;");
        Label name = new Label(s.name());
        name.getStyleClass().add("card-title");
        name.setStyle("-fx-font-size: 14px;");
        Label hex = new Label(s.hex());
        hex.getStyleClass().add("muted");
        VBox box = new VBox(6, color, name, hex);
        box.setPadding(new Insets(10));
        box.setPrefWidth(172);
        box.getStyleClass().add("card");
        box.setStyle("-fx-border-color: transparent;");
        box.setOnMouseClicked(e -> {
            ClipboardContent cc = new ClipboardContent();
            cc.putString(s.hex());
            Clipboard.getSystemClipboard().setContent(cc);
            status.setText("Copiado " + s.hex() + "  (" + s.name() + ")");
            reset.playFromStart();
        });
        return box;
    }
}
