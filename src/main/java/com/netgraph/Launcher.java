package com.netgraph;

/**
 * Punto de entrada. Se usa una clase aparte (que NO extiende Application) para que
 * el proyecto tambien arranque desde NetBeans / un JAR con JavaFX en el classpath.
 */
public class Launcher {
    public static void main(String[] args) {
        App.main(args);
    }
}
