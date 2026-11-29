package edu.pe.susalud.model;

import java.util.List;

/** Estructura neutral para Chart.js: el origen de los datos (demo o real) es irrelevante para la vista. */
public record GraficoDatos(List<String> etiquetas, List<Serie> series) {
    public record Serie(String nombre, List<Number> valores) {}

    public static GraficoDatos de(List<String> etiquetas, String nombre, List<Number> valores) {
        return new GraficoDatos(etiquetas, List.of(new Serie(nombre, valores)));
    }
}
