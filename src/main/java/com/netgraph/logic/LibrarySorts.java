package com.netgraph.logic;

import java.lang.reflect.Method;
import java.util.Comparator;

/**
 * dsaj.sorting.MergeSort y dsaj.sorting.QuickSort son clases con acceso de paquete
 * (no son public) en la libreria del libro. Se invocan por reflexion para poder
 * usarlas tal cual, sin modificar ni copiar el codigo original.
 */
public final class LibrarySorts {

    private LibrarySorts() { }

    private static final Method MERGE = find("dsaj.sorting.MergeSort", "mergeSort", Object[].class, Comparator.class);
    private static final Method QUICK = find("dsaj.sorting.QuickSort", "quickSortInPlace", Object[].class, Comparator.class);

    private static Method find(String cls, String name, Class<?>... params) {
        try {
            Method m = Class.forName(cls).getDeclaredMethod(name, params);
            m.setAccessible(true);
            return m;
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new ExceptionInInitializerError("No se pudo acceder a " + cls + "." + name + ": " + e);
        }
    }

    /** dsaj.sorting.MergeSort.mergeSort(K[], Comparator) */
    public static void mergeSort(Integer[] data, Comparator<Integer> comp) {
        call(MERGE, data, comp);
    }

    /** dsaj.sorting.QuickSort.quickSortInPlace(K[], Comparator) */
    public static void quickSortInPlace(Integer[] data, Comparator<Integer> comp) {
        call(QUICK, data, comp);
    }

    private static void call(Method m, Object a, Object b) {
        try {
            m.invoke(null, a, b);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
