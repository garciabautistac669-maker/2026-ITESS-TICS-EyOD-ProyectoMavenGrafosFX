package com.netgraph.logic;

import dsaj.recursion.ArraySum;
import dsaj.recursion.Factorial;
import dsaj.recursion.Fibonacci;

import java.util.ArrayList;
import java.util.List;

/**
 * Demostraciones de RECURSION con dsaj.recursion (Factorial, Fibonacci, ArraySum).
 * No depende de JavaFX.
 */
public class RecursionLab {

    /** Traza las llamadas de factorial(n) y devuelve el resultado de la libreria al final. */
    public static List<String> factorial(int n) {
        List<String> out = new ArrayList<>();
        if (n < 0) {
            out.add("El factorial no esta definido para negativos");
            return out;
        }
        if (n > 12) {
            out.add("n > 12 desborda un int (limite de Factorial.factorial de la libreria)");
            return out;
        }
        for (int k = n; k >= 1; k--)
            out.add(indent(n - k) + "factorial(" + k + ") = " + k + " * factorial(" + (k - 1) + ")");
        out.add(indent(n) + "factorial(0) = 1   <- caso base");
        for (int k = 1; k <= n; k++) {
            int v = Factorial.factorial(k);
            out.add(indent(n - k) + "factorial(" + k + ") devuelve " + v);
        }
        out.add("");
        out.add("Resultado (libreria): " + n + "! = " + Factorial.factorial(n));
        return out;
    }

    /** Compara Fibonacci exponencial vs lineal; n entre 0 y 40. */
    public static List<String> fibonacci(int n) {
        List<String> out = new ArrayList<>();
        if (n < 0 || n > 40) {
            out.add("Usa un n entre 0 y 40 (fibonacciBad es exponencial)");
            return out;
        }
        long t0 = System.nanoTime();
        long bad = Fibonacci.fibonacciBad(n);
        double msBad = (System.nanoTime() - t0) / 1e6;
        t0 = System.nanoTime();
        long good = Fibonacci.fibonacciGood(n)[0];
        double msGood = (System.nanoTime() - t0) / 1e6;
        out.add("fibonacciBad(" + n + ")  = " + bad + "   (" + String.format("%.3f", msBad) + " ms)  -> O(2^n)");
        out.add("fibonacciGood(" + n + ") = " + good + "   (" + String.format("%.3f", msGood) + " ms)  -> O(n)");
        return out;
    }

    /** Suma recursiva lineal y binaria de un arreglo. */
    public static List<String> arraySum(int[] data) {
        List<String> out = new ArrayList<>();
        out.add("Arreglo: " + java.util.Arrays.toString(data));
        out.add("linearSum (n llamadas recursivas)       = " + ArraySum.linearSum(data, data.length));
        out.add("binarySum (divide y venceras, log n niv.) = " + ArraySum.binarySum(data, 0, data.length - 1));
        return out;
    }

    private static String indent(int level) {
        return "   ".repeat(level);
    }
}
