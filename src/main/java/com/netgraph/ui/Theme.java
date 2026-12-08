package com.netgraph.ui;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.Objects;

/** Colores, tipografia y recursos compartidos (logo, hoja de estilos). */
public final class Theme {

    private Theme() { }

    public static final Color BG       = Color.web("#0f1630");
    public static final Color PANEL    = Color.web("#18224a");
    public static final Color NODE     = Color.web("#2b3a7a");
    public static final Color NODE_DIM = Color.web("#1d2756");
    public static final Color BORDER   = Color.web("#5b6bb0");
    public static final Color ACCENT   = Color.web("#38e1c6");
    public static final Color BLUE     = Color.web("#5b8cff");
    public static final Color ORANGE   = Color.web("#ffb454");
    public static final Color RED      = Color.web("#ef5b6c");
    public static final Color GREEN    = Color.web("#4ade80");
    public static final Color TEXT     = Color.web("#e8ecff");
    public static final Color MUTED    = Color.web("#8c97c4");
    public static final Color DARK     = Color.web("#0b1230");

    /** Un color de la paleta con su nombre. */
    public record Swatch(String name, Color color) {
        public String hex() {
            return String.format("#%02X%02X%02X",
                    (int) Math.round(color.getRed() * 255),
                    (int) Math.round(color.getGreen() * 255),
                    (int) Math.round(color.getBlue() * 255));
        }
    }

    /** Paleta oficial de NetGraph: 20 colores distintos. */
    public static final java.util.List<Swatch> PALETTE = java.util.List.of(
            new Swatch("Turquesa",      Color.web("#38E1C6")),
            new Swatch("Azul",          Color.web("#5B8CFF")),
            new Swatch("Naranja",       Color.web("#FFB454")),
            new Swatch("Rojo",          Color.web("#EF5B6C")),
            new Swatch("Verde",         Color.web("#4ADE80")),
            new Swatch("Violeta",       Color.web("#A78BFA")),
            new Swatch("Rosa",          Color.web("#F472B6")),
            new Swatch("Amarillo",      Color.web("#FACC15")),
            new Swatch("Cian",          Color.web("#22D3EE")),
            new Swatch("Indigo",        Color.web("#6366F1")),
            new Swatch("Lima",          Color.web("#A3E635")),
            new Swatch("Coral",         Color.web("#FB7185")),
            new Swatch("Ambar",         Color.web("#F59E0B")),
            new Swatch("Esmeralda",     Color.web("#10B981")),
            new Swatch("Fucsia",        Color.web("#D946EF")),
            new Swatch("Cielo",         Color.web("#38BDF8")),
            new Swatch("Cafe",          Color.web("#A16207")),
            new Swatch("Gris azulado",  Color.web("#64748B")),
            new Swatch("Azul marino",   Color.web("#1E2A5A")),
            new Swatch("Blanco hueso",  Color.web("#E8ECFF")));

    private static Image logo;

    public static Image logoImage() {
        if (logo == null) {
            logo = new Image(Objects.requireNonNull(
                    Theme.class.getResourceAsStream("/images/benito.png"), "Falta /images/benito.png"));
        }
        return logo;
    }

    public static ImageView logo(double size) {
        ImageView iv = new ImageView(logoImage());
        iv.setFitWidth(size);
        iv.setFitHeight(size);
        iv.setPreserveRatio(true);
        iv.setSmooth(true);
        return iv;
    }

    public static String css() {
        return Objects.requireNonNull(Theme.class.getResource("/css/netgraph.css")).toExternalForm();
    }

    public static Font font(FontWeight weight, double size) {
        return Font.font("Segoe UI", weight, size);
    }
}
