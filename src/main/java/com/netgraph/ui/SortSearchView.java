package com.netgraph.ui;

import com.netgraph.logic.RecursionLab;
import com.netgraph.logic.SearchLab;
import com.netgraph.logic.SortLab;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.Arrays;
import java.util.Random;

/** Modulo de ORDENAMIENTO y BUSQUEDA (con recursion y comparativa de tiempos). */
public class SortSearchView extends BorderPane {

    public SortSearchView() {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().addAll(
                new Tab("Ordenamiento", new SortPane()),
                new Tab("Busqueda", new SearchPane()),
                new Tab("Recursion", new RecursionPane()),
                new Tab("Comparativa de tiempos", new BenchmarkPane()));
        setCenter(tabs);
    }

    // ==================================================================
    //  ORDENAMIENTO
    // ==================================================================
    private static class SortPane extends BorderPane {
        private final ComboBox<SortLab.Algorithm> algBox = Ui.combo(Arrays.asList(SortLab.Algorithm.values()));
        private final ComboBox<SortLab.Pattern> patBox = Ui.combo(Arrays.asList(SortLab.Pattern.values()));
        private final Slider sizeSlider = new Slider(8, 80, 30);
        private final Slider speedSlider = new Slider(0.25, 8, 1);
        private final Label sizeLabel = new Label();
        private final Label info = new Label();
        private final Label complexity = Ui.muted("");
        private final CanvasPane canvas = new CanvasPane();
        private final javafx.scene.control.Button playBtn;

        private int[] base;
        private SortLab.Result res;
        private int idx;
        private boolean finished;
        private final Timeline timeline = new Timeline();

        SortPane() {
            VBox panel = Ui.sidePanel(310);
            sizeLabel.getStyleClass().add("stat");
            info.getStyleClass().add("stat");
            info.setWrapText(true);
            sizeSlider.setBlockIncrement(1);
            sizeSlider.valueProperty().addListener((o, a, b) -> {
                sizeLabel.setText("Elementos: " + b.intValue());
            });
            sizeLabel.setText("Elementos: 30");
            speedSlider.valueProperty().addListener((o, a, b) -> timeline.setRate(b.doubleValue()));

            playBtn = Ui.primary("Ordenar", this::togglePlay);
            panel.getChildren().addAll(
                    Ui.section("Algoritmo"), algBox, complexity,
                    Ui.section("Datos"), patBox, sizeLabel, sizeSlider,
                    Ui.button("Generar datos", this::generate),
                    Ui.section("Animacion"), new Label("Velocidad"), speedSlider,
                    playBtn,
                    Ui.button("Reiniciar", this::restart),
                    info);

            timeline.getKeyFrames().add(new KeyFrame(Duration.millis(40), e -> advance()));
            timeline.setCycleCount(Animation.INDEFINITE);
            algBox.valueProperty().addListener((o, a, b) -> {
                restart();
                complexity.setText("Complejidad: " + b.complexity);
            });
            patBox.valueProperty().addListener((o, a, b) -> generate());

            setLeft(panel);
            setCenter(canvas);
            BorderPane.setMargin(canvas, new Insets(14));
            canvas.setPainter(this::paint);
            complexity.setText("Complejidad: " + algBox.getValue().complexity);
            generate();
        }

        private void generate() {
            timeline.stop();
            base = SortLab.generate((int) sizeSlider.getValue(), patBox.getValue(), System.nanoTime());
            restart();
        }

        private void restart() {
            timeline.stop();
            playBtn.setText("Ordenar");
            res = null;
            idx = 0;
            finished = false;
            info.setText("");
            canvas.repaint();
        }

        private void togglePlay() {
            if (timeline.getStatus() == Animation.Status.RUNNING) {
                timeline.pause();
                playBtn.setText("Continuar");
                return;
            }
            if (res == null || finished) {
                res = SortLab.trace(algBox.getValue(), base);
                idx = 0;
                finished = false;
                info.setText("Comparaciones: " + res.comparisons + "\nEscrituras: " + res.writes
                        + "\nPasos animados: " + res.frames.size());
            }
            timeline.setRate(speedSlider.getValue());
            timeline.play();
            playBtn.setText("Pausar");
        }

        private void advance() {
            if (res == null) return;
            if (idx < res.frames.size() - 1) {
                idx++;
            } else {
                timeline.stop();
                finished = true;
                playBtn.setText("Ordenar de nuevo");
            }
            canvas.repaint();
        }

        private void paint(GraphicsContext g) {
            double w = canvas.getWidth(), h = canvas.getHeight();
            g.setFill(Theme.PANEL);
            g.fillRoundRect(0, 0, w, h, 16, 16);
            int[] data = res == null ? base : res.frames.get(idx).data;
            int a = res == null ? -1 : res.frames.get(idx).a;
            int b = res == null ? -1 : res.frames.get(idx).b;
            boolean done = finished;
            int n = data.length;
            int max = 1;
            for (int v : data) max = Math.max(max, v);
            double left = 24, right = 24, top = 50, bottom = 30;
            double bw = (w - left - right) / n;
            double usable = h - top - bottom;
            Draw.text(g, algBox.getValue().label, w / 2, 26, Theme.MUTED, 14, FontWeight.BOLD);
            for (int i = 0; i < n; i++) {
                double bh = Math.max(3, usable * data[i] / max);
                Color c = Theme.BLUE;
                if (done) c = Theme.GREEN;
                else if (i == a) c = Theme.ORANGE;
                else if (i == b) c = Theme.ACCENT;
                g.setFill(c);
                g.fillRoundRect(left + i * bw + 1, h - bottom - bh, Math.max(1, bw - 2), bh, 4, 4);
                if (bw >= 24)
                    Draw.text(g, String.valueOf(data[i]), left + i * bw + bw / 2, h - bottom + 14,
                            Theme.MUTED, 11, FontWeight.NORMAL);
            }
        }
    }

    // ==================================================================
    //  BUSQUEDA
    // ==================================================================
    private static class SearchPane extends BorderPane {
        private final ComboBox<String> algBox = Ui.combo(Arrays.asList("Busqueda binaria", "Busqueda lineal"));
        private final TextField targetField = new TextField();
        private final TextArea log = Ui.log(260);
        private final CanvasPane canvas = new CanvasPane();
        private int[] data;
        private SearchLab.Result res;
        private int stepIdx = -1;
        private boolean done;
        private Timeline anim;

        SearchPane() {
            VBox panel = Ui.sidePanel(310);
            targetField.setPromptText("Valor a buscar");
            targetField.setOnAction(e -> search());
            panel.getChildren().addAll(
                    Ui.section("Algoritmo"), algBox,
                    Ui.muted("El arreglo esta ordenado. La binaria se contrasta con dsaj.recursion.BinarySearch de la libreria."),
                    Ui.section("Valor"), targetField,
                    Ui.primary("Buscar", this::search),
                    Ui.button("Nuevo arreglo", this::generate),
                    Ui.section("Pasos"), log);
            setLeft(panel);
            setCenter(canvas);
            BorderPane.setMargin(canvas, new Insets(14));
            canvas.setPainter(this::paint);
            generate();
        }

        private void generate() {
            stop();
            Random rnd = new Random();
            data = new int[20];
            int v = 1 + rnd.nextInt(5);
            for (int i = 0; i < data.length; i++) {
                data[i] = v;
                v += 1 + rnd.nextInt(7);
            }
            res = null;
            stepIdx = -1;
            done = false;
            log.setText("Arreglo: " + Arrays.toString(data) + "\n");
            canvas.repaint();
        }

        private void stop() {
            if (anim != null) anim.stop();
        }

        private void search() {
            stop();
            int target;
            try {
                target = Integer.parseInt(targetField.getText().trim());
            } catch (NumberFormatException ex) {
                log.appendText("Escribe un entero valido\n");
                return;
            }
            boolean binary = algBox.getSelectionModel().getSelectedIndex() == 0;
            res = binary ? SearchLab.binary(data, target) : SearchLab.linear(data, target);
            log.setText("Buscando " + target + " con " + algBox.getValue() + "\n");
            stepIdx = -1;
            done = false;
            final SearchLab.Result r = res;
            anim = new Timeline();
            for (int i = 0; i < r.steps.size(); i++) {
                final int k = i;
                anim.getKeyFrames().add(new KeyFrame(Duration.millis(750 * (i + 1)), e -> {
                    stepIdx = k;
                    log.appendText((k + 1) + ". " + r.steps.get(k).text + "\n");
                    canvas.repaint();
                }));
            }
            final int t = target;
            anim.getKeyFrames().add(new KeyFrame(Duration.millis(750 * (r.steps.size() + 1)), e -> {
                done = true;
                log.appendText(r.index >= 0
                        ? "Encontrado " + t + " en el indice " + r.index + " (" + r.steps.size() + " pasos)\n"
                        : "El valor " + t + " NO esta en el arreglo (" + r.steps.size() + " pasos)\n");
                if (algBox.getSelectionModel().getSelectedIndex() == 0)
                    log.appendText("Contraste con la libreria (BinarySearch): " + (r.libraryAgrees ? "coincide" : "NO coincide") + "\n");
                canvas.repaint();
            }));
            anim.play();
            canvas.repaint();
        }

        private void paint(GraphicsContext g) {
            double w = canvas.getWidth(), h = canvas.getHeight();
            g.setFill(Theme.PANEL);
            g.fillRoundRect(0, 0, w, h, 16, 16);
            int n = data.length;
            double bw = Math.min(52, (w - 40) / n);
            double bh = 52;
            double x0 = (w - bw * n) / 2, y = h / 2 - bh / 2;
            Draw.text(g, algBox.getValue(), w / 2, 28, Theme.MUTED, 14, FontWeight.BOLD);
            SearchLab.Step st = (res != null && stepIdx >= 0) ? res.steps.get(stepIdx) : null;
            boolean binary = algBox.getSelectionModel().getSelectedIndex() == 0;
            for (int i = 0; i < n; i++) {
                Color fill = Theme.NODE;
                Color txt = Theme.TEXT;
                if (st != null) {
                    boolean inside = binary ? (i >= st.low && i <= st.high) : (i >= st.mid);
                    if (!inside) fill = Theme.NODE_DIM;
                    if (i == st.mid) {
                        fill = st.found ? Theme.GREEN : Theme.ORANGE;
                        txt = Theme.DARK;
                    }
                }
                g.setFill(fill);
                g.fillRoundRect(x0 + i * bw + 2, y, bw - 4, bh, 10, 10);
                g.setStroke(Theme.BLUE);
                g.setLineWidth(1.5);
                g.strokeRoundRect(x0 + i * bw + 2, y, bw - 4, bh, 10, 10);
                Draw.text(g, String.valueOf(data[i]), x0 + i * bw + bw / 2, y + bh / 2, txt, 14, FontWeight.BOLD);
                Draw.text(g, String.valueOf(i), x0 + i * bw + bw / 2, y + bh + 16, Theme.MUTED, 11, FontWeight.NORMAL);
            }
            if (st != null && binary) {
                Draw.text(g, "low", x0 + st.low * bw + bw / 2, y - 34, Theme.ACCENT, 13, FontWeight.BOLD);
                Draw.text(g, "mid", x0 + st.mid * bw + bw / 2, y - 16, Theme.ORANGE, 13, FontWeight.BOLD);
                Draw.text(g, "high", x0 + st.high * bw + bw / 2, y + bh + 40, Theme.ACCENT, 13, FontWeight.BOLD);
            }
            if (done && res != null)
                Draw.text(g, res.index >= 0 ? "Encontrado en el indice " + res.index : "No encontrado",
                        w / 2, h - 36, res.index >= 0 ? Theme.GREEN : Theme.RED, 18, FontWeight.BOLD);
        }
    }

    // ==================================================================
    //  RECURSION
    // ==================================================================
    private static class RecursionPane extends BorderPane {
        private final ComboBox<String> demoBox = Ui.combo(Arrays.asList(
                "Factorial (n!)", "Fibonacci: exponencial vs lineal", "Suma de un arreglo (lineal vs binaria)"));
        private final TextField nField = new TextField("5");
        private final TextArea out = new TextArea();

        RecursionPane() {
            VBox panel = Ui.sidePanel(310);
            nField.setPromptText("n");
            out.setEditable(false);
            out.getStyleClass().add("mono");
            panel.getChildren().addAll(
                    Ui.section("Ejemplo (dsaj.recursion)"), demoBox,
                    Ui.section("n"), nField,
                    Ui.muted("Factorial: 0-12.  Fibonacci: 0-40.  Suma: cantidad de elementos."),
                    Ui.primary("Ejecutar", this::run));
            setLeft(panel);
            setCenter(out);
            BorderPane.setMargin(out, new Insets(14));
            run();
        }

        private void run() {
            int n;
            try {
                n = Integer.parseInt(nField.getText().trim());
            } catch (NumberFormatException ex) {
                out.setText("Escribe un entero valido");
                return;
            }
            java.util.List<String> lines;
            switch (demoBox.getSelectionModel().getSelectedIndex()) {
                case 0:  lines = RecursionLab.factorial(n); break;
                case 1:  lines = RecursionLab.fibonacci(n); break;
                default:
                    int size = Math.max(1, Math.min(n, 30));
                    int[] arr = new int[size];
                    for (int i = 0; i < size; i++) arr[i] = i + 1;
                    lines = RecursionLab.arraySum(arr);
                    break;
            }
            out.setText(String.join("\n", lines));
        }
    }

    // ==================================================================
    //  COMPARATIVA DE TIEMPOS
    // ==================================================================
    private static class BenchmarkPane extends BorderPane {
        private final ComboBox<Integer> sizes = Ui.combo(Arrays.asList(100, 500, 1000, 2000, 5000, 10000));
        private final Label status = Ui.muted("Elige n y pulsa Medir.");
        private final BarChart<String, Number> chart;

        BenchmarkPane() {
            VBox panel = Ui.sidePanel(310);
            CategoryAxis x = new CategoryAxis();
            NumberAxis y = new NumberAxis();
            y.setLabel("milisegundos");
            chart = new BarChart<>(x, y);
            chart.setLegendVisible(false);
            chart.setAnimated(false);
            chart.setTitle("Tiempo de ordenar n datos aleatorios");
            panel.getChildren().addAll(
                    Ui.section("Tamano n"), sizes,
                    Ui.primary("Medir", this::measure),
                    status,
                    Ui.muted("Merge Sort y Quick Sort son los de la libreria (dsaj.sorting); los otros tres son implementaciones propias."));
            setLeft(panel);
            setCenter(chart);
            BorderPane.setMargin(chart, new Insets(14));
        }

        private void measure() {
            final int n = sizes.getValue();
            status.setText("Midiendo n = " + n + " ...");
            Task<double[]> task = new Task<double[]>() {
                @Override
                protected double[] call() {
                    return SortLab.benchmark(n);
                }
            };
            task.setOnSucceeded(e -> {
                double[] ms = task.getValue();
                XYChart.Series<String, Number> s = new XYChart.Series<>();
                SortLab.Algorithm[] algs = SortLab.Algorithm.values();
                for (int i = 0; i < algs.length; i++)
                    s.getData().add(new XYChart.Data<String, Number>(algs[i].name(), ms[i]));
                chart.getData().clear();
                chart.getData().add(s);
                status.setText("Listo: n = " + n);
            });
            task.setOnFailed(e -> status.setText("Error: " + task.getException()));
            Thread t = new Thread(task, "benchmark");
            t.setDaemon(true);
            t.start();
        }
    }
}
