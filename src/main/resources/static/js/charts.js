const D = window.DATA || {};
const MESES = [
  "Ene",
  "Feb",
  "Mar",
  "Abr",
  "May",
  "Jun",
  "Jul",
  "Ago",
  "Sep",
  "Oct",
  "Nov",
  "Dic",
];
const PAL = [
  "#2563EB",
  "#38BDF8",
  "#22C55E",
  "#F59E0B",
  "#A78BFA",
  "#F472B6",
  "#14B8A6",
  "#EF4444",
  "#EAB308",
  "#64748B",
];
const fmt = (n) =>
  new Intl.NumberFormat("es-PE", { maximumFractionDigits: 2 }).format(n);
const compacto = (v) =>
  new Intl.NumberFormat("es-PE", { notation: "compact" }).format(v);
const REG = [];
if (window.Chart) {
  Chart.defaults.color = "#94A3B8";
  Chart.defaults.font.family = "Inter, sans-serif";
  Chart.defaults.borderColor = "rgba(148,163,184,.12)";
}

function etiquetasParaGrafico(clave, etiquetas) {
  if (clave !== "sexo") return etiquetas.slice();
  return etiquetas.map((etiqueta) => {
    const codigo = String(etiqueta).trim().replace(/^código\s*/i, "");
    if (codigo === "2") return "Masculino";
    if (codigo === "1") return "Femenino";
    return etiqueta;
  });
}

function crear(el, tipo, d, opt) {
  if (!el || !d || !window.Chart) return;
  const circ = tipo === "doughnut" || tipo === "pie",
    horiz = opt.includes("horizontal"),
    stack = opt.includes("stacked");
  const labels = etiquetasParaGrafico(el.dataset.chart, d.etiquetas);
  const ds = d.series.map((s, i) => {
    const c = PAL[i % PAL.length];
    return {
      label: s.nombre,
      data: s.valores.slice(),
      backgroundColor: circ ? PAL : tipo === "line" ? c + "33" : c,
      borderColor: circ ? "#151F32" : c,
      borderWidth: 2,
      fill: tipo === "line" && d.series.length === 1,
      tension: 0.35,
      borderRadius: tipo === "bar" ? 5 : 0,
      pointRadius: tipo === "line" ? 3 : 0,
      pointBackgroundColor: c,
    };
  });
  const val = {
    beginAtZero: true,
    stacked: stack,
    ticks: { callback: compacto },
  };
  const cat = { stacked: stack, grid: { display: false } };
  const ch = new Chart(el, {
    type: tipo,
    data: { labels, datasets: ds },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      indexAxis: horiz ? "y" : "x",
      cutout: circ ? "62%" : undefined,
      plugins: {
        legend: {
          display: circ || d.series.length > 1,
          position: "bottom",
          labels: { usePointStyle: true, boxWidth: 8 },
        },
        tooltip: {
          backgroundColor: "#0B1120",
          borderColor: "#2563EB",
          borderWidth: 1,
          padding: 10,
          callbacks: {
            label: (c) => {
              if (circ) {
                const t = c.dataset.data.reduce((a, b) => a + b, 0);
                return ` ${c.label}: ${fmt(c.raw)} (${((c.raw / t) * 100).toFixed(1)}%)`;
              }
              return ` ${c.dataset.label}: ${fmt(c.raw)}`;
            },
          },
        },
      },
      scales: circ ? {} : horiz ? { x: val, y: cat } : { x: cat, y: val },
    },
  });
  REG.push({
    ch,
    labels: labels.slice(),
    data: ds.map((x) => x.data.slice()),
    mensual: opt.includes("mensual"),
  });
}

document
  .querySelectorAll("canvas[data-chart]")
  .forEach((el) =>
    crear(el, el.dataset.type, D[el.dataset.chart], el.dataset.opt || ""),
  );
