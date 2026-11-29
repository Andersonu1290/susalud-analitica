package edu.pe.susalud.model;

/** Filtros de consulta. Los meses son índices 0-11 (Ene-Dic). departamento/clinica = null significa "todos". */
public record Filtro(int desde, int hasta, String departamento, String clinica) {
    public static Filtro de(Integer d, Integer h, String dep, String cl) {
        int a = d == null ? 0 : Math.max(0, Math.min(11, d));
        int b = h == null ? 11 : Math.max(0, Math.min(11, h));
        if (b < a) { int t = a; a = b; b = t; }
        return new Filtro(a, b, vacio(dep), vacio(cl));
    }
    public static Filtro todos() { return de(null, null, null, null); }
    private static String vacio(String s) { return s == null || s.isBlank() ? null : s; }
}
