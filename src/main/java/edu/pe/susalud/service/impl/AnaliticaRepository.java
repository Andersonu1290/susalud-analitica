package edu.pe.susalud.service.impl;

import edu.pe.susalud.model.*;
import edu.pe.susalud.model.GraficoDatos.Serie;
import org.bson.Document;
import org.bson.types.Decimal128;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.*;

@Repository
@ConditionalOnProperty(name = "susalud.modo", havingValue = "REAL")
public class AnaliticaRepository {
    public static final List<String> MESES = List.of(
            "Ene", "Feb", "Mar", "Abr", "May", "Jun",
            "Jul", "Ago", "Sep", "Oct", "Nov", "Dic");
    private static final String ATENCIONES = "atenciones_octubre";

    private record DepartamentoInfo(String nombre, double lat, double lng) {}

    private static final Map<String, DepartamentoInfo> DEPARTAMENTOS = Map.ofEntries(
            Map.entry("01", new DepartamentoInfo("Amazonas", -6.23, -77.87)),
            Map.entry("02", new DepartamentoInfo("Áncash", -9.53, -77.53)),
            Map.entry("03", new DepartamentoInfo("Apurímac", -13.64, -72.88)),
            Map.entry("04", new DepartamentoInfo("Arequipa", -16.40, -71.54)),
            Map.entry("05", new DepartamentoInfo("Ayacucho", -13.16, -74.22)),
            Map.entry("06", new DepartamentoInfo("Cajamarca", -7.16, -78.50)),
            Map.entry("07", new DepartamentoInfo("Callao", -12.05, -77.12)),
            Map.entry("08", new DepartamentoInfo("Cusco", -13.53, -71.97)),
            Map.entry("09", new DepartamentoInfo("Huancavelica", -12.79, -74.98)),
            Map.entry("10", new DepartamentoInfo("Huánuco", -9.93, -76.24)),
            Map.entry("11", new DepartamentoInfo("Ica", -14.07, -75.73)),
            Map.entry("12", new DepartamentoInfo("Junín", -12.07, -75.21)),
            Map.entry("13", new DepartamentoInfo("La Libertad", -8.11, -79.03)),
            Map.entry("14", new DepartamentoInfo("Lambayeque", -6.77, -79.84)),
            Map.entry("15", new DepartamentoInfo("Lima", -12.05, -77.04)),
            Map.entry("16", new DepartamentoInfo("Loreto", -3.75, -73.25)),
            Map.entry("17", new DepartamentoInfo("Madre de Dios", -12.59, -69.19)),
            Map.entry("18", new DepartamentoInfo("Moquegua", -17.19, -70.93)),
            Map.entry("19", new DepartamentoInfo("Pasco", -10.68, -76.26)),
            Map.entry("20", new DepartamentoInfo("Piura", -5.19, -80.63)),
            Map.entry("21", new DepartamentoInfo("Puno", -15.84, -70.02)),
            Map.entry("22", new DepartamentoInfo("San Martín", -6.03, -76.97)),
            Map.entry("23", new DepartamentoInfo("Tacna", -18.01, -70.25)),
            Map.entry("24", new DepartamentoInfo("Tumbes", -3.57, -80.45)),
            Map.entry("25", new DepartamentoInfo("Ucayali", -8.38, -74.55)));

    private final MongoTemplate mongo;

    public AnaliticaRepository(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    private static double num(Object value) {
        if (value instanceof Decimal128 decimal) return decimal.doubleValue();
        return value instanceof Number number ? number.doubleValue() : 0;
    }

    private static long longNum(Object value) {
        return (long) num(value);
    }

    private List<Document> aggregateAtenciones(List<Document> stages) {
        return mongo.getCollection(ATENCIONES).aggregate(stages).into(new ArrayList<>());
    }

    private long distinctCount(String field) {
        Document result = mongo.getCollection(ATENCIONES).aggregate(List.of(
                new Document("$match", new Document(field,
                        new Document("$ne", null))),
                new Document("$group", new Document("_id", "$" + field)),
                new Document("$count", "total")))
                .allowDiskUse(true)
                .first();
        return result == null ? 0 : longNum(result.get("total"));
    }

    private static List<Document> pipeline(Filtro filtro) {
        Document date = new Document("$toString", "$VFECPRES_ATE");
        Document ubigeo = new Document("$toString", "$UBIGEOIPRESS_ATE");
        Document monthText = new Document("$substrBytes", List.of(date, 4, 2));
        Document addFields = new Document("_period",
                new Document("$concat", List.of(
                        new Document("$substrBytes", List.of(date, 0, 4)),
                        "-",
                        monthText)))
                .append("_month", new Document("$toInt", monthText))
                .append("_departmentCode", new Document("$substrBytes", List.of(ubigeo, 0, 2)));
        Document match = new Document("_month",
                new Document("$gte", filtro.desde() + 1).append("$lte", filtro.hasta() + 1));

        if (filtro.departamento() != null) {
            match.put("_departmentCode", codigoDepartamento(filtro.departamento()));
        }
        if (filtro.clinica() != null) {
            match.put("VCODIPRESS_FAC", filtro.clinica());
        }

        return new ArrayList<>(List.of(
                new Document("$addFields", addFields),
                new Document("$match", match)));
    }

    private static String codigoDepartamento(String nombre) {
        return DEPARTAMENTOS.entrySet().stream()
                .filter(entry -> entry.getValue().nombre().equalsIgnoreCase(nombre))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse("__sin_departamento__");
    }

    private static String nombreDepartamento(String codigo) {
        DepartamentoInfo info = DEPARTAMENTOS.get(codigo);
        return info == null ? "UBIGEO " + codigo : info.nombre();
    }

    private static DepartamentoInfo ubicacionDepartamento(String nombre) {
        return DEPARTAMENTOS.values().stream()
                .filter(info -> info.nombre().equalsIgnoreCase(nombre))
                .findFirst()
                .orElse(new DepartamentoInfo(nombre, 0, 0));
    }

    public Indicadores indicadores() {
        var collection = mongo.getCollection(ATENCIONES);
        Document sumas = collection.aggregate(List.of(
                new Document("$group", new Document("_id", null)
                        .append("gastoCubierto", new Document("$sum", "$VTOTGASTCUBSIGV_ATE"))
                        .append("totalLiquidado", new Document("$sum", "$VTOTLIQIAFAS_ATE")))))
                .first();
        long pacientes = distinctCount("VNUMDOCIDEN_ATE");
        int ipress = Math.toIntExact(distinctCount("VCODIPRESS_FAC"));
        return new Indicadores(
                collection.countDocuments(),
                pacientes,
                ipress,
                sumas == null ? 0 : num(sumas.get("gastoCubierto")),
                sumas == null ? 0 : num(sumas.get("totalLiquidado")));
    }

    public GraficoDatos evolucion(Filtro filtro) {
        List<String> periodos = new ArrayList<>();
        List<Number> atenciones = new ArrayList<>();
        if (filtro.departamento() != null || filtro.clinica() != null) {
            monthlyAtenciones(filtro).forEach((periodo, total) -> {
                periodos.add(periodo);
                atenciones.add(total);
            });
            return GraficoDatos.de(periodos, "Atenciones", atenciones);
        }
        for (Document document : mongo.find(
                new Query().with(Sort.by(Sort.Direction.ASC, "periodo")),
                Document.class, "resumen_mes")) {
            String periodo = document.getString("periodo");
            if (periodo == null || !pasaMes(filtro, periodo)) continue;
            periodos.add(periodo);
            atenciones.add(num(document.get("total_atenciones")));
        }
        return GraficoDatos.de(periodos, "Atenciones", atenciones);
    }

    private Map<String, Long> monthlyAtenciones(Filtro filtro) {
        List<Document> stages = pipeline(filtro);
        stages.add(new Document("$group", new Document("_id", "$_period")
                .append("total", new Document("$sum", 1))));
        stages.add(new Document("$sort", new Document("_id", 1)));

        Map<String, Long> totals = new LinkedHashMap<>();
        for (Document document : aggregateAtenciones(stages)) {
            totals.put(document.getString("_id"), longNum(document.get("total")));
        }
        return totals;
    }

    private static boolean pasaMes(Filtro filtro, String periodo) {
        int month = mesDelPeriodo(periodo);
        return month >= filtro.desde() + 1 && month <= filtro.hasta() + 1;
    }

    private static int mesDelPeriodo(String periodo) {
        if (periodo == null) {
            throw new IllegalArgumentException("Período inválido en resumen_mes; se esperaba YYYY-MM");
        }
        try {
            return YearMonth.parse(periodo).getMonthValue();
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Período inválido en resumen_mes: " + periodo, exception);
        }
    }

    public GraficoDatos trimestre(Filtro filtro) {
        long[] totals = new long[4];
        if (filtro.departamento() != null || filtro.clinica() != null) {
            monthlyAtenciones(filtro).forEach((periodo, total) -> {
                int quarter = (mesDelPeriodo(periodo) - 1) / 3;
                totals[quarter] += total;
            });
            return GraficoDatos.de(List.of("T1", "T2", "T3", "T4"), "Atenciones",
                    Arrays.stream(totals).<Number>mapToObj(total -> total).toList());
        }
        for (Document document : mongo.find(
                new Query().with(Sort.by(Sort.Direction.ASC, "periodo")),
                Document.class, "resumen_mes")) {
            String periodo = document.getString("periodo");
            if (periodo == null || !pasaMes(filtro, periodo)) continue;
            int quarter = (mesDelPeriodo(periodo) - 1) / 3;
            totals[quarter] += longNum(document.get("total_atenciones"));
        }
        return GraficoDatos.de(List.of("T1", "T2", "T3", "T4"), "Atenciones",
                Arrays.stream(totals).<Number>mapToObj(total -> total).toList());
    }

    public GraficoDatos tipo(Filtro filtro) {
        List<String> types = new ArrayList<>();
        List<Number> totals = new ArrayList<>();
        if (filtro.desde() != 0 || filtro.hasta() != 11
                || filtro.departamento() != null || filtro.clinica() != null) {
            List<Document> stages = pipeline(filtro);
            stages.add(new Document("$group", new Document("_id", "$VTITPRORESPRES_ATE")
                    .append("total", new Document("$sum", 1))));
            stages.add(new Document("$sort", new Document("total", -1)));
            for (Document document : aggregateAtenciones(stages)) {
                types.add("Tipo " + Objects.toString(document.get("_id"), "sin dato"));
                totals.add(longNum(document.get("total")));
            }
            return GraficoDatos.de(types, "Atenciones", totals);
        }
        for (Document document : mongo.find(
                new Query().with(Sort.by(Sort.Direction.DESC, "total_atenciones")),
                Document.class, "tipos_profesionales")) {
            types.add("Tipo " + document.get("tipo_profesional"));
            totals.add(num(document.get("total_atenciones")));
        }
        return GraficoDatos.de(types, "Atenciones", totals);
    }

    public List<Atencion> detalle(Filtro filtro) {
        List<Document> stages = pipeline(filtro);
        stages.add(new Document("$group", new Document("_id", new Document("periodo", "$_period")
                        .append("departamento", "$_departmentCode")
                        .append("clinica", "$VCODIPRESS_FAC"))
                .append("cantidad", new Document("$sum", 1))));
        stages.add(new Document("$sort", new Document("_id.periodo", 1)
                .append("_id.departamento", 1)));

        List<Atencion> rows = new ArrayList<>();
        for (Document document : aggregateAtenciones(stages)) {
            Document key = document.get("_id", Document.class);
            String code = key.getString("departamento");
            rows.add(new Atencion(
                    key.getString("periodo"),
                    (int) longNum(document.get("cantidad")),
                    nombreDepartamento(code),
                    Objects.toString(key.get("clinica"), "")));
        }
        return rows;
    }

    public List<String> departamentosNombres() {
        return departamentos().stream().map(Departamento::nombre).sorted().toList();
    }

    public List<String> clinicasNombres() {
        return mongo.getCollection(ATENCIONES).distinct("VCODIPRESS_FAC", String.class)
                .into(new ArrayList<>()).stream()
                .filter(Objects::nonNull)
                .sorted()
                .toList();
    }

    public List<Diagnostico> diagnosticos() {
        List<Diagnostico> diagnoses = new ArrayList<>();
        for (Document document : mongo.find(
                new Query().with(Sort.by(Sort.Direction.DESC, "total_atenciones")).limit(50),
                Document.class, "resumen_diagnosticos")) {
            diagnoses.add(new Diagnostico(
                    document.getString("diagnostico"),
                    "Sin descripción",
                    longNum(document.get("total_atenciones"))));
        }
        return diagnoses;
    }

    public GraficoDatos topDiagnosticos(int count) {
        List<Diagnostico> diagnoses = diagnosticos();
        List<Diagnostico> top = diagnoses.subList(0, Math.min(count, diagnoses.size()));
        return GraficoDatos.de(
                top.stream().map(Diagnostico::codigo).toList(),
                "Atenciones",
                top.stream().<Number>map(Diagnostico::atenciones).toList());
    }

    public GraficoDatos distribucionDx() {
        return topDiagnosticos(8);
    }

    public List<String> departamentosConDiagnosticos() {
        return mongo.getCollection("diagnosticos_departamento")
                .distinct("departamento", String.class)
                .into(new ArrayList<>()).stream()
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
    }

    public GraficoDatos diagnosticosPorDepartamento(String departamento) {
        if (departamento == null || departamento.isBlank()) {
            return GraficoDatos.de(List.of(), "Atenciones", List.of());
        }
        Query query = Query.query(Criteria.where("departamento").is(departamento))
                .with(Sort.by(Sort.Direction.ASC, "posicion"))
                .limit(10);
        List<Diagnostico> diagnoses = mongo.find(
                query, Document.class, "diagnosticos_departamento").stream()
                .map(document -> new Diagnostico(
                        document.getString("diagnostico"),
                        "Sin descripción",
                        longNum(document.get("total_atenciones"))))
                .toList();
        return GraficoDatos.de(
                diagnoses.stream().map(Diagnostico::codigo).toList(),
                "Atenciones",
                diagnoses.stream().<Number>map(Diagnostico::atenciones).toList());
    }

    public GraficoDatos evolucionDx() {
        List<Diagnostico> top = diagnosticos().stream().limit(3).toList();
        if (top.isEmpty()) return GraficoDatos.de(List.of(), "Atenciones", List.of());

        List<Document> stages = pipeline(Filtro.todos());
        stages.add(new Document("$match", new Document("VPRIDIAGCIE_ATE",
                new Document("$in", top.stream().map(Diagnostico::codigo).toList()))));
        stages.add(new Document("$group", new Document("_id", new Document("periodo", "$_period")
                        .append("diagnostico", "$VPRIDIAGCIE_ATE"))
                .append("total", new Document("$sum", 1))));
        stages.add(new Document("$sort", new Document("_id.periodo", 1)));

        Map<String, Map<String, Long>> totalsByPeriod = new TreeMap<>();
        for (Document document : aggregateAtenciones(stages)) {
            Document key = document.get("_id", Document.class);
            totalsByPeriod.computeIfAbsent(key.getString("periodo"), ignored -> new HashMap<>())
                    .put(key.getString("diagnostico"), longNum(document.get("total")));
        }
        List<String> periods = new ArrayList<>(totalsByPeriod.keySet());
        List<Serie> series = top.stream()
                .map(diagnosis -> new Serie(diagnosis.codigo(), periods.stream()
                        .<Number>map(period -> totalsByPeriod.get(period)
                                .getOrDefault(diagnosis.codigo(), 0L))
                        .toList()))
                .toList();
        return new GraficoDatos(periods, series);
    }

    public List<Demografia> demografia() {
        List<Demografia> rows = new ArrayList<>();
        for (Document document : mongo.find(
                new Query().with(Sort.by(Sort.Direction.ASC, "rango_edad")),
                Document.class, "resumen_edad")) {
            rows.add(new Demografia(
                    document.getString("rango_edad"),
                    longNum(document.get("total_atenciones"))));
        }
        return rows;
    }

    public GraficoDatos sexo() {
        List<Document> stages = List.of(
                new Document("$group", new Document("_id", "$VSEXOPAC_ATE")
                        .append("total", new Document("$sum", 1))),
                new Document("$sort", new Document("total", -1)));
        List<String> labels = new ArrayList<>();
        List<Number> totals = new ArrayList<>();
        for (Document document : aggregateAtenciones(stages)) {
            labels.add("Código " + Objects.toString(document.get("_id"), "sin dato"));
            totals.add(longNum(document.get("total")));
        }
        return GraficoDatos.de(labels, "Atenciones", totals);
    }

    public GraficoDatos edad() {
        List<Demografia> rows = demografia();
        return GraficoDatos.de(
                rows.stream().map(Demografia::grupo).toList(),
                "Atenciones",
                rows.stream().<Number>map(Demografia::total).toList());
    }

    public List<Departamento> departamentos() {
        List<Departamento> rows = new ArrayList<>();
        for (Document document : mongo.find(
                new Query().with(Sort.by(Sort.Direction.DESC, "total_atenciones")),
                Document.class, "resumen_departamento")) {
            String name = document.getString("departamento");
            DepartamentoInfo info = ubicacionDepartamento(name);
            rows.add(new Departamento(name, info.lat(), info.lng(),
                    longNum(document.get("total_atenciones"))));
        }
        return rows;
    }

    public GraficoDatos deptosGrafico(int count) {
        List<Departamento> all = departamentos();
        List<Departamento> top = all.subList(0, Math.min(count, all.size()));
        return GraficoDatos.de(
                top.stream().map(Departamento::nombre).toList(),
                "Atenciones",
                top.stream().<Number>map(Departamento::atenciones).toList());
    }

    public GraficoDatos finanzasMensual(Filtro filtro) {
        List<Document> stages = pipeline(filtro);
        stages.add(new Document("$group", new Document("_id", "$_period")
                .append("gasto", new Document("$sum", "$VTOTGASTCUBSIGV_ATE"))
                .append("liquidado", new Document("$sum", "$VTOTLIQIAFAS_ATE"))));
        stages.add(new Document("$sort", new Document("_id", 1)));

        List<String> periods = new ArrayList<>();
        List<Number> expenses = new ArrayList<>();
        List<Number> liquidated = new ArrayList<>();
        for (Document document : aggregateAtenciones(stages)) {
            periods.add(document.getString("_id"));
            expenses.add(num(document.get("gasto")) / 1_000_000);
            liquidated.add(num(document.get("liquidado")) / 1_000_000);
        }
        return new GraficoDatos(periods, List.of(
                new Serie("Gasto cubierto (S/ millones)", expenses),
                new Serie("Liquidado IAFAS (S/ millones)", liquidated)));
    }

    public GraficoDatos gastoEvolucion() {
        GraficoDatos totals = finanzasMensual(Filtro.todos());
        return new GraficoDatos(totals.etiquetas(),
                List.of(totals.series().get(0)));
    }

    public List<Finanzas> clinicas() {
        List<Document> stages = List.of(
                new Document("$group", new Document("_id", "$VCODIPRESS_FAC")
                        .append("gasto", new Document("$sum", "$VTOTGASTCUBSIGV_ATE"))
                        .append("liquidado", new Document("$sum", "$VTOTLIQIAFAS_ATE"))),
                new Document("$sort", new Document("gasto", -1)));
        List<Finanzas> rows = new ArrayList<>();
        for (Document document : aggregateAtenciones(stages)) {
            Object id = document.get("_id");
            if (id != null) {
                rows.add(new Finanzas(id.toString(),
                        num(document.get("gasto")),
                        num(document.get("liquidado"))));
            }
        }
        return rows;
    }

    public GraficoDatos clinicasGrafico() {
        List<Finanzas> rows = clinicas();
        return new GraficoDatos(
                rows.stream().map(Finanzas::clinica).toList(),
                List.of(
                        new Serie("Gasto cubierto (S/ millones)", rows.stream()
                                .<Number>map(row -> row.gastoCubierto() / 1_000_000).toList()),
                        new Serie("Liquidado IAFAS (S/ millones)", rows.stream()
                                .<Number>map(row -> row.liquidado() / 1_000_000).toList())));
    }

    public List<FilaReporte> filas(Filtro filtro) {
        List<Document> stages = pipeline(filtro);
        stages.add(new Document("$group", new Document("_id", new Document("periodo", "$_period")
                        .append("departamento", "$_departmentCode"))
                .append("atenciones", new Document("$sum", 1))
                .append("gasto", new Document("$sum", "$VTOTGASTCUBSIGV_ATE"))
                .append("liquidado", new Document("$sum", "$VTOTLIQIAFAS_ATE"))));
        stages.add(new Document("$sort", new Document("_id.periodo", 1)
                .append("_id.departamento", 1)));

        Map<String, Long> patientsByGroup = pacientesPorPeriodoYDepartamento(filtro);
        List<FilaReporte> rows = new ArrayList<>();
        for (Document document : aggregateAtenciones(stages)) {
            Document key = document.get("_id", Document.class);
            String period = key.getString("periodo");
            String department = key.getString("departamento");
            rows.add(new FilaReporte(
                    period,
                    nombreDepartamento(department),
                    longNum(document.get("atenciones")),
                    patientsByGroup.getOrDefault(period + "|" + department, 0L),
                    num(document.get("gasto")),
                    num(document.get("liquidado"))));
        }
        return rows;
    }

    private Map<String, Long> pacientesPorPeriodoYDepartamento(Filtro filtro) {
        List<Document> stages = pipeline(filtro);
        stages.add(new Document("$match", new Document("VNUMDOCIDEN_ATE",
                new Document("$exists", true).append("$ne", null))));
        stages.add(new Document("$group", new Document("_id", new Document("periodo", "$_period")
                .append("departamento", "$_departmentCode")
                .append("paciente", "$VNUMDOCIDEN_ATE"))));
        stages.add(new Document("$group", new Document("_id", new Document("periodo", "$_id.periodo")
                        .append("departamento", "$_id.departamento"))
                .append("pacientes", new Document("$sum", 1))));

        Map<String, Long> rows = new HashMap<>();
        for (Document document : aggregateAtenciones(stages)) {
            Document key = document.get("_id", Document.class);
            rows.put(key.getString("periodo") + "|" + key.getString("departamento"),
                    longNum(document.get("pacientes")));
        }
        return rows;
    }
}
