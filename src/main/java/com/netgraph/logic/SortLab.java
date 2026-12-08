package com.netgraph.logic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Laboratorio de ORDENAMIENTO. Burbuja, seleccion e insercion son implementaciones
 * propias; Quick Sort usa dsaj.sorting.QuickSort de la libreria y Merge Sort usa
 * dsaj.sorting.MergeSort (en el benchmark) y una version instrumentada para animar.
 * No depende de JavaFX.
 */
public class SortLab {

    public enum Algorithm {
        BURBUJA("Burbuja (Bubble Sort)", "O(n^2)"),
        SELECCION("Seleccion (Selection Sort)", "O(n^2)"),
        INSERCION("Insercion (Insertion Sort)", "O(n^2)"),
        MERGE("Mezcla (Merge Sort)", "O(n log n)"),
        QUICK("Rapido (Quick Sort, libreria)", "O(n log n) promedio");

        public final String label;
        public final String complexity;

        Algorithm(String label, String complexity) {
            this.label = label;
            this.complexity = complexity;
        }

        @Override
        public String toString() { return label; }
    }

    /** Un cuadro de la animacion: estado del arreglo y barras resaltadas. */
    public static class Frame {
        public final int[] data;
        public final int a, b;          // indices resaltados (-1 = ninguno)

        Frame(int[] data, int a, int b) {
            this.data = data.clone();
            this.a = a;
            this.b = b;
        }
    }

    public static class Result {
        public final List<Frame> frames = new ArrayList<>();
        public long comparisons;
        public long writes;
        public int[] sorted;
    }

    public enum Pattern { ALEATORIO, INVERTIDO, CASI_ORDENADO }

    public static int[] generate(int n, Pattern pattern, long seed) {
        List<Integer> l = new ArrayList<>();
        for (int i = 1; i <= n; i++) l.add(i);
        Random rnd = new Random(seed);
        switch (pattern) {
            case INVERTIDO:
                Collections.reverse(l);
                break;
            case CASI_ORDENADO:
                for (int k = 0; k < Math.max(1, n / 10); k++) Collections.swap(l, rnd.nextInt(n), rnd.nextInt(n));
                break;
            case ALEATORIO:
            default:
                Collections.shuffle(l, rnd);
        }
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = l.get(i);
        return out;
    }

    private static final int MAX_FRAMES = 4000;

    /** Ejecuta el algoritmo registrando cada paso. */
    public static Result trace(Algorithm alg, int[] input) {
        int[] a = input.clone();
        Result r = new Result();
        switch (alg) {
            case BURBUJA:   bubble(a, r);    break;
            case SELECCION: selection(a, r); break;
            case INSERCION: insertion(a, r); break;
            case MERGE:     merge(a, r);     break;
            case QUICK:
            default:        quick(a, r);     break;
        }
        r.frames.add(new Frame(a, -1, -1));
        r.sorted = a;
        thin(r);
        return r;
    }

    private static void thin(Result r) {
        if (r.frames.size() <= MAX_FRAMES) return;
        List<Frame> out = new ArrayList<>();
        double step = r.frames.size() / (double) MAX_FRAMES;
        for (double i = 0; i < r.frames.size(); i += step) out.add(r.frames.get((int) i));
        out.add(r.frames.get(r.frames.size() - 1));
        r.frames.clear();
        r.frames.addAll(out);
    }

    private static void bubble(int[] a, Result r) {
        int n = a.length;
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                r.comparisons++;
                r.frames.add(new Frame(a, j, j + 1));
                if (a[j] > a[j + 1]) {
                    int t = a[j]; a[j] = a[j + 1]; a[j + 1] = t;
                    r.writes += 2;
                    swapped = true;
                    r.frames.add(new Frame(a, j, j + 1));
                }
            }
            if (!swapped) break;
        }
    }

    private static void selection(int[] a, Result r) {
        int n = a.length;
        for (int i = 0; i < n - 1; i++) {
            int min = i;
            for (int j = i + 1; j < n; j++) {
                r.comparisons++;
                r.frames.add(new Frame(a, min, j));
                if (a[j] < a[min]) min = j;
            }
            if (min != i) {
                int t = a[i]; a[i] = a[min]; a[min] = t;
                r.writes += 2;
                r.frames.add(new Frame(a, i, min));
            }
        }
    }

    private static void insertion(int[] a, Result r) {
        for (int i = 1; i < a.length; i++) {
            int cur = a[i];
            int j = i - 1;
            while (j >= 0) {
                r.comparisons++;
                r.frames.add(new Frame(a, j, j + 1));
                if (a[j] <= cur) break;
                a[j + 1] = a[j];
                r.writes++;
                j--;
            }
            a[j + 1] = cur;
            r.writes++;
            r.frames.add(new Frame(a, j + 1, -1));
        }
    }

    /** Version instrumentada del mergeSort de la libreria (divide, ordena mitades, mezcla). */
    private static void merge(int[] a, Result r) {
        mergeSort(a, 0, a.length - 1, r);
    }

    private static void mergeSort(int[] a, int lo, int hi, Result r) {
        if (lo >= hi) return;
        int mid = (lo + hi) / 2;
        mergeSort(a, lo, mid, r);
        mergeSort(a, mid + 1, hi, r);
        int[] s1 = Arrays.copyOfRange(a, lo, mid + 1);
        int[] s2 = Arrays.copyOfRange(a, mid + 1, hi + 1);
        int i = 0, j = 0, n = hi - lo + 1;
        while (i + j < n) {
            boolean takeLeft;
            if (j == s2.length) takeLeft = true;
            else if (i == s1.length) takeLeft = false;
            else {
                r.comparisons++;
                takeLeft = s1[i] < s2[j];
            }
            a[lo + i + j] = takeLeft ? s1[i++] : s2[j++];
            r.writes++;
            r.frames.add(new Frame(a, lo + i + j - 1, -1));
        }
    }

    /** Quick Sort real de la libreria; cada comparacion captura el estado del arreglo. */
    private static void quick(int[] a, Result r) {
        Integer[] boxed = new Integer[a.length];
        for (int i = 0; i < a.length; i++) boxed[i] = a[i];
        java.util.Comparator<Integer> comp = (x, y) -> {
            r.comparisons++;
            int[] snap = new int[boxed.length];
            int ix = -1, iy = -1;
            for (int i = 0; i < boxed.length; i++) {
                snap[i] = boxed[i];
                if (ix < 0 && boxed[i].equals(x)) ix = i;
                if (iy < 0 && boxed[i].equals(y)) iy = i;
            }
            r.frames.add(new Frame(snap, ix, iy));
            return Integer.compare(x, y);
        };
        LibrarySorts.quickSortInPlace(boxed, comp);
        for (int i = 0; i < a.length; i++) a[i] = boxed[i];
    }

    // ------------------------------------------------------------------
    //  Benchmark (sin animacion)
    // ------------------------------------------------------------------

    /** Tiempo en milisegundos de ordenar 'n' elementos aleatorios con cada algoritmo. */
    public static double[] benchmark(int n) {
        Algorithm[] algs = Algorithm.values();
        double[] ms = new double[algs.length];
        int[] base = generate(n, Pattern.ALEATORIO, 42);
        for (int k = 0; k < algs.length; k++) {
            long best = Long.MAX_VALUE;
            for (int rep = 0; rep < 3; rep++) {
                long t0 = System.nanoTime();
                plain(algs[k], base.clone());
                best = Math.min(best, System.nanoTime() - t0);
            }
            ms[k] = best / 1_000_000.0;
        }
        return ms;
    }

    private static void plain(Algorithm alg, int[] a) {
        switch (alg) {
            case BURBUJA:
                for (int i = 0; i < a.length - 1; i++)
                    for (int j = 0; j < a.length - 1 - i; j++)
                        if (a[j] > a[j + 1]) { int t = a[j]; a[j] = a[j + 1]; a[j + 1] = t; }
                break;
            case SELECCION:
                for (int i = 0; i < a.length - 1; i++) {
                    int m = i;
                    for (int j = i + 1; j < a.length; j++) if (a[j] < a[m]) m = j;
                    int t = a[i]; a[i] = a[m]; a[m] = t;
                }
                break;
            case INSERCION:
                for (int i = 1; i < a.length; i++) {
                    int cur = a[i], j = i - 1;
                    while (j >= 0 && a[j] > cur) { a[j + 1] = a[j]; j--; }
                    a[j + 1] = cur;
                }
                break;
            case MERGE: {
                Integer[] b = box(a);
                LibrarySorts.mergeSort(b, Integer::compare);
                break;
            }
            case QUICK:
            default: {
                Integer[] b = box(a);
                LibrarySorts.quickSortInPlace(b, Integer::compare);
                break;
            }
        }
    }

    private static Integer[] box(int[] a) {
        Integer[] b = new Integer[a.length];
        for (int i = 0; i < a.length; i++) b[i] = a[i];
        return b;
    }
}
