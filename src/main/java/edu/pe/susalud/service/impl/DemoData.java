package edu.pe.susalud.service.impl;

import edu.pe.susalud.model.*;
import edu.pe.susalud.model.GraficoDatos.Serie;

import java.util.*;
import java.util.stream.*;

/**
 * Datos SIMULADOS del modo DEMO. No son resultados reales de SUSALUD.
 * En la integración real, los servicios dejan de usar esta clase y consumen la API REST (Spark).
 */
final class DemoData {
    private DemoData() {}

    static final List<String> MESES = List.of("Ene","Feb","Mar","Abr","May","Jun","Jul","Ago","Sep","Oct","Nov","Dic");
    static final int[] POR_MES = {118400,121900,134200,129800,141600,138300,146900,152400,149100,158700,162300,171800};
    static final long TOTAL = IntStream.of(POR_MES).asLongStream().sum();
    static final long PACIENTES = 684_250;
    static final double GASTO = 842_315_480.50;
    static final double[] GASTO_MES = new double[12];
    static final double[] LIQ_MES = new double[12];
    static {
        for (int i = 0; i < 12; i++) {
            GASTO_MES[i] = GASTO * POR_MES[i] / TOTAL;
            LIQ_MES[i] = GASTO_MES[i] * (0.83 + 0.025 * Math.sin(i));
        }
    }
    static final double LIQUIDADO = DoubleStream.of(LIQ_MES).sum();

    static final String[] CL = {"Clínica Demo San Isidro","Clínica Demo Miraflores","Clínica Demo Surco","Clínica Demo La Molina",
        "Clínica Demo Arequipa Centro","Clínica Demo Trujillo","Clínica Demo Piura","Clínica Demo Chiclayo","Clínica Demo Cusco","Clínica Demo Callao"};
    static final int[] CL_PESO = {100,88,81,74,63,57,49,44,38,35};

    static final String[][] DX = {
        {"J00","Rinofaringitis aguda (resfriado común)","96420"},{"K02","Caries dental","88150"},
        {"R10","Dolor abdominal y pélvico","74310"},{"J02","Faringitis aguda","69870"},
        {"N39","Otros trastornos del sistema urinario","61240"},{"M54","Dorsalgia","58960"},
        {"K29","Gastritis y duodenitis","54130"},{"R51","Cefalea","49780"},
        {"J06","Infecciones agudas de vías respiratorias superiores","46210"},{"E11","Diabetes mellitus tipo 2","41850"},
        {"I10","Hipertensión esencial (primaria)","39420"},{"Z00","Examen médico general","36700"},
        {"A09","Diarrea y gastroenteritis de presunto origen infeccioso","33280"},
        {"H52","Trastornos de la refracción y de la acomodación","30140"},{"L30","Otras dermatitis","27560"}};

    static final String[][] DEP = {
        {"Lima","-12.05","-77.04","520"},{"Arequipa","-16.40","-71.54","62"},{"La Libertad","-8.11","-79.03","55"},
        {"Piura","-5.19","-80.63","48"},{"Lambayeque","-6.77","-79.84","40"},{"Cusco","-13.53","-71.97","36"},
        {"Junín","-12.07","-75.21","34"},{"Cajamarca","-7.16","-78.50","14"},{"Ica","-14.07","-75.73","30"},
        {"Áncash","-9.53","-77.53","22"},{"Loreto","-3.75","-73.25","18"},{"San Martín","-6.03","-76.97","12"},
        {"Huánuco","-9.93","-76.24","9"},{"Puno","-15.84","-70.02","10"},{"Tacna","-18.01","-70.25","14"},
        {"Ucayali","-8.38","-74.55","8"},{"Ayacucho","-13.16","-74.22","6"},{"Tumbes","-3.57","-80.45","9"},
        {"Moquegua","-17.19","-70.93","6"},{"Pasco","-10.68","-76.26","3"},{"Huancavelica","-12.79","-74.98","2"},
        {"Apurímac","-13.64","-72.88","3"},{"Amazonas","-6.23","-77.87","3"},{"Madre de Dios","-12.59","-69.19","4"},
        {"Callao","-12.05","-77.12","70"}};
    static final List<String> DEP4 = List.of("Lima","Arequipa","La Libertad","Piura");

    static List<Number> escala(long total, int... pesos) {
        long s = IntStream.of(pesos).sum();
        return IntStream.of(pesos).<Number>mapToObj(p -> Math.round((double) total * p / s)).toList();
    }
    static List<Number> mill(double[] v) {
        return DoubleStream.of(v).<Number>mapToObj(x -> Math.round(x / 1e4) / 100.0).toList();
    }

    static Indicadores indicadores() { return new Indicadores(TOTAL, PACIENTES, 412, GASTO, LIQUIDADO); }

    static GraficoDatos evolucion() {
        return GraficoDatos.de(MESES, "Atenciones", IntStream.of(POR_MES).<Number>mapToObj(v -> v).toList());
    }
    static GraficoDatos trimestre() {
        List<Number> q = new ArrayList<>();
        for (int i = 0; i < 12; i += 3) q.add(POR_MES[i] + POR_MES[i + 1] + POR_MES[i + 2]);
        return GraficoDatos.de(List.of("T1","T2","T3","T4"), "Atenciones", q);
    }
    static GraficoDatos tipoAtencion() {
        return GraficoDatos.de(List.of("Consulta externa","Emergencia","Procedimientos","Hospitalización","Otros"),
                "Atenciones", escala(TOTAL, 61, 18, 12, 6, 3));
    }

    static final List<String> GRUPOS = List.of("0-11","12-17","18-29","30-44","45-59","60-74","75+");
    static final int[] G_PESO = {9,5,17,26,22,15,6};

    static GraficoDatos sexo() {
        return GraficoDatos.de(List.of("Femenino","Masculino"), "Pacientes", escala(PACIENTES, 58, 42));
    }
    static GraficoDatos edad() { return GraficoDatos.de(GRUPOS, "Atenciones", escala(TOTAL, G_PESO)); }
    static List<Demografia> demografia() {
        List<Number> t = escala(TOTAL, G_PESO);
        List<Demografia> out = new ArrayList<>();
        for (int i = 0; i < GRUPOS.size(); i++) {
            out.add(new Demografia(GRUPOS.get(i), t.get(i).longValue()));
        }
        return out;
    }
    static List<Diagnostico> diagnosticos() {
        return Arrays.stream(DX).map(d -> new Diagnostico(d[0], d[1], Integer.parseInt(d[2]))).toList();
    }
    static GraficoDatos topDiagnosticos(int n) {
        List<Diagnostico> l = diagnosticos().subList(0, n);
        return GraficoDatos.de(l.stream().map(d -> d.codigo() + " · " + (d.descripcion().length() > 26 ? d.descripcion().substring(0, 26) + "…" : d.descripcion())).toList(),
                "Atenciones", l.stream().<Number>map(Diagnostico::atenciones).toList());
    }
    static GraficoDatos distribucionDx() {
        List<Diagnostico> l = diagnosticos().subList(0, 8);
        List<String> et = new ArrayList<>(l.stream().map(Diagnostico::codigo).toList());
        List<Number> v = new ArrayList<>(l.stream().<Number>map(Diagnostico::atenciones).toList());
        et.add("Otros");
        v.add(TOTAL - l.stream().mapToLong(Diagnostico::atenciones).sum());
        return GraficoDatos.de(et, "Atenciones", v);
    }
    static GraficoDatos evolucionDx() {
        List<Serie> s = new ArrayList<>();
        for (Diagnostico d : diagnosticos().subList(0, 3)) {
            double sh = d.atenciones() / (double) TOTAL;
            s.add(new Serie(d.codigo(), IntStream.of(POR_MES).<Number>mapToObj(v -> Math.round(v * sh)).toList()));
        }
        return new GraficoDatos(MESES, s);
    }

    static List<Departamento> departamentos() {
        long sum = Arrays.stream(DEP).mapToLong(d -> Long.parseLong(d[3])).sum();
        return Arrays.stream(DEP)
            .map(d -> new Departamento(d[0], Double.parseDouble(d[1]), Double.parseDouble(d[2]),
                    (int) Math.round(TOTAL * Double.parseDouble(d[3]) / sum)))
            .sorted(Comparator.comparingLong(Departamento::atenciones).reversed()).toList();
    }
    static GraficoDatos deptosGrafico(int n) {
        List<Departamento> l = departamentos().subList(0, n);
        return GraficoDatos.de(l.stream().map(Departamento::nombre).toList(), "Atenciones",
                l.stream().<Number>map(Departamento::atenciones).toList());
    }

    static GraficoDatos finanzasMensual() {
        return new GraficoDatos(MESES, List.of(new Serie("Gasto cubierto (S/ millones)", mill(GASTO_MES)),
                new Serie("Liquidado IAFAS (S/ millones)", mill(LIQ_MES))));
    }
    static GraficoDatos gastoEvolucion() {
        return GraficoDatos.de(MESES, "Gasto cubierto (S/ millones)", mill(GASTO_MES));
    }
    static List<Finanzas> clinicas() {
        double sw = IntStream.of(CL_PESO).sum();
        List<Finanzas> out = new ArrayList<>();
        for (int i = 0; i < CL.length; i++) {
            double g = GASTO * 0.45 * CL_PESO[i] / sw;
            out.add(new Finanzas(CL[i], g, g * (0.88 - 0.012 * i)));
        }
        return out;
    }
    static GraficoDatos clinicasGrafico() {
        List<Finanzas> l = clinicas().stream()
                .sorted(Comparator.comparingDouble(Finanzas::gastoCubierto).reversed())
                .limit(10)
                .toList();
        return new GraficoDatos(l.stream().map(Finanzas::clinica).toList(), List.of(
            new Serie("Gasto cubierto (S/ millones)", l.stream().<Number>map(f -> Math.round(f.gastoCubierto() / 1e4) / 100.0).toList()),
            new Serie("Liquidado IAFAS (S/ millones)", l.stream().<Number>map(f -> Math.round(f.liquidado() / 1e4) / 100.0).toList())));
    }

    static List<FilaReporte> filas() {
        List<Departamento> ds = departamentos();
        List<FilaReporte> out = new ArrayList<>();
        for (int m = 0; m < 12; m++) {
            for (String n : DEP4) {
                double sh = ds.stream().filter(x -> x.nombre().equals(n)).findFirst().orElseThrow().atenciones() / (double) TOTAL;
                long at = Math.round(POR_MES[m] * sh);
                out.add(new FilaReporte(MESES.get(m), n, at, Math.round(at * (double) PACIENTES / TOTAL), GASTO_MES[m] * sh, LIQ_MES[m] * sh));
            }
        }
        return out;
    }
    static List<Atencion> detalle() {
        List<FilaReporte> f = filas();
        return IntStream.range(0, f.size())
            .mapToObj(i -> new Atencion(f.get(i).periodo(), f.get(i).atenciones(), f.get(i).departamento(), CL[i % CL.length])).toList();
    }
    // ---------- Versiones con filtros (DEMO) ----------
    static double factor(Filtro f) {
        double x = 1;
        if (f.departamento() != null)
            x *= departamentos().stream().filter(d -> d.nombre().equals(f.departamento()))
                    .mapToDouble(d -> d.atenciones() / (double) TOTAL).findFirst().orElse(1);
        if (f.clinica() != null)
            for (int i = 0; i < CL.length; i++)
                if (CL[i].equals(f.clinica())) x *= CL_PESO[i] / (double) IntStream.of(CL_PESO).sum();
        return x;
    }
    static GraficoDatos evolucion(Filtro f) {
        double k = factor(f);
        List<Number> v = new ArrayList<>();
        for (int i = f.desde(); i <= f.hasta(); i++) v.add(Math.round(POR_MES[i] * k));
        return GraficoDatos.de(MESES.subList(f.desde(), f.hasta() + 1), "Atenciones", v);
    }
    static GraficoDatos trimestre(Filtro f) {
        double k = factor(f);
        long[] q = new long[4];
        for (int i = f.desde(); i <= f.hasta(); i++) q[i / 3] += Math.round(POR_MES[i] * k);
        return GraficoDatos.de(List.of("T1","T2","T3","T4"), "Atenciones", LongStream.of(q).<Number>mapToObj(x -> x).toList());
    }
    static GraficoDatos tipoAtencion(Filtro f) {
        long total = 0;
        for (int i = f.desde(); i <= f.hasta(); i++) total += POR_MES[i];
        return GraficoDatos.de(List.of("Consulta externa","Emergencia","Procedimientos","Hospitalización","Otros"),
                "Atenciones", escala(Math.round(total * factor(f)), 61, 18, 12, 6, 3));
    }
    private static boolean pasa(Filtro f, String mes, String dep) {
        int m = MESES.indexOf(mes);
        return m >= f.desde() && m <= f.hasta() && (f.departamento() == null || dep.equals(f.departamento()));
    }
    static List<FilaReporte> filas(Filtro f) {
        return filas().stream().filter(r -> pasa(f, r.periodo(), r.departamento())).toList();
    }
    static List<Atencion> detalle(Filtro f) {
        List<FilaReporte> all = filas();
        List<Atencion> out = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            FilaReporte r = all.get(i);
            String cl = CL[i % CL.length];
            if (pasa(f, r.periodo(), r.departamento()) && (f.clinica() == null || cl.equals(f.clinica())))
                out.add(new Atencion(r.periodo(), r.atenciones(), r.departamento(), cl));
        }
        return out;
    }
}
