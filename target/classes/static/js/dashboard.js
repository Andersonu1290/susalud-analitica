const REAL = document.body.classList.contains("real");
if (window.lucide) lucide.createIcons();
document
  .getElementById("menuBtn")
  ?.addEventListener("click", () => document.body.classList.toggle("nav-open"));

function toast(msg) {
  const t = document.createElement("div");
  t.className = "toast-demo";
  t.textContent = msg;
  document.body.appendChild(t);
  setTimeout(() => t.remove(), 2600);
}

function prepararReportePdf(tabla) {
  const header = document.querySelector("[data-print-report]");
  if (!header) return;

  const valorSeleccionado = (name, fallback) => {
    const select = document.querySelector(`.filtros select[name="${name}"]`);
    return select?.selectedOptions[0]?.textContent.trim() || fallback;
  };
  const setDato = (name, value) => {
    const target = header.querySelector(`[data-print-${name}]`);
    if (target) target.textContent = value;
  };

  setDato(
    "periodo",
    `${valorSeleccionado("desde", "Todos")} – ${valorSeleccionado("hasta", "Todos")}`,
  );
  setDato("departamento", valorSeleccionado("depto", "Todos"));
  setDato(
    "filas",
    tabla.querySelectorAll("tbody tr:not([hidden])").length.toLocaleString("es-PE"),
  );
  setDato(
    "generado",
    new Intl.DateTimeFormat("es-PE", {
      dateStyle: "medium",
      timeStyle: "short",
    }).format(new Date()),
  );
}

// Buscador de tablas (en el navegador)
document.querySelectorAll("[data-buscar]").forEach((i) =>
  i.addEventListener("input", () => {
    const q = i.value.toLowerCase();
    document
      .querySelectorAll("#" + i.dataset.buscar + " tbody tr")
      .forEach((r) => (r.hidden = !r.textContent.toLowerCase().includes(q)));
  }),
);

// Exportación (CSV / Excel / PDF) de lo que muestra la tabla
document.querySelectorAll("[data-export]").forEach((b) =>
  b.addEventListener("click", () => {
    const tipo = b.dataset.export,
      t = document.querySelector("table[data-filtrable]");
    if (tipo === "pdf") {
      prepararReportePdf(t);
      window.print();
      return;
    }
    const aviso = REAL ? [] : [["DATOS SIMULADOS - MODO DEMO"]];
    const filas = [...t.querySelectorAll("tr")]
      .filter((r) => !r.hidden)
      .map((r) => [...r.cells].map((c) => c.textContent.trim()));
    let blob, name;
    if (tipo === "csv") {
      const csv =
        "\ufeff" +
        [...aviso, ...filas]
          .map((r) => r.map((c) => '"' + c.replace(/"/g, '""') + '"').join(","))
          .join("\r\n");
      blob = new Blob([csv], { type: "text/csv;charset=utf-8" });
      name = "reporte_susalud.csv";
    } else {
      const html =
        '<html><head><meta charset="UTF-8"></head><body><table>' +
        [...aviso, ...filas]
          .map(
            (r) =>
              "<tr>" + r.map((c) => "<td>" + c + "</td>").join("") + "</tr>",
          )
          .join("") +
        "</table></body></html>";
      blob = new Blob([html], { type: "application/vnd.ms-excel" });
      name = "reporte_susalud.xls";
    }
    const a = document.createElement("a");
    a.href = URL.createObjectURL(blob);
    a.download = name;
    a.click();
    toast("Exportado: " + name);
  }),
);
