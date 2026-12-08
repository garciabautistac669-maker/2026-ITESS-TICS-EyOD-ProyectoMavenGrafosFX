package com.netgraph.logic;

import dsaj.recursion.BinarySearch;

import java.util.ArrayList;
import java.util.List;

/**
 * Laboratorio de BUSQUEDA: lineal y binaria. La binaria se contrasta contra
 * dsaj.recursion.BinarySearch de la libreria. No depende de JavaFX.
 */
public class SearchLab {

    /** Un paso de la busqueda: intervalo [low, high], posicion revisada y texto. */
    public static class Step {
        public final int low, mid, high;
        public final boolean found;
        public final String text;

        Step(int low, int mid, int high, boolean found, String text) {
            this.low = low;
            this.mid = mid;
            this.high = high;
            this.found = found;
            this.text = text;
        }
    }

    public static class Result {
        public final List<Step> steps = new ArrayList<>();
        public int index = -1;
        public boolean libraryAgrees = true;
    }

    public static Result linear(int[] data, int target) {
        Result r = new Result();
        for (int i = 0; i < data.length; i++) {
            boolean hit = data[i] == target;
            r.steps.add(new Step(-1, i, -1, hit,
                    "data[" + i + "] = " + data[i] + (hit ? " == " : " != ") + target));
            if (hit) { r.index = i; break; }
        }
        return r;
    }

    /** data debe estar ordenado de menor a mayor. */
    public static Result binary(int[] data, int target) {
        Result r = new Result();
        int low = 0, high = data.length - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            if (data[mid] == target) {
                r.steps.add(new Step(low, mid, high, true, "data[" + mid + "] = " + data[mid] + " == " + target + " -> encontrado"));
                r.index = mid;
                break;
            } else if (target < data[mid]) {
                r.steps.add(new Step(low, mid, high, false, "data[" + mid + "] = " + data[mid] + " > " + target + " -> buscar a la izquierda"));
                high = mid - 1;
            } else {
                r.steps.add(new Step(low, mid, high, false, "data[" + mid + "] = " + data[mid] + " < " + target + " -> buscar a la derecha"));
                low = mid + 1;
            }
        }
        // contraste con la libreria (recursiva e iterativa)
        boolean lib = BinarySearch.binarySearch(data, target);
        boolean libIt = BinarySearch.binarySearchIterative(data, target);
        r.libraryAgrees = lib == (r.index >= 0) && libIt == lib;
        return r;
    }
}
