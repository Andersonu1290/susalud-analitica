(function () {
  const REAL = document.body.classList.contains("real");
  const map = L.map("mapa").setView([-9.2, -75.0], 5);
  L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", {
    attribution:
      '© <a href="https://www.openstreetmap.org/copyright">OpenStreetMap contributors</a>',
    maxZoom: 10,
    minZoom: 4,
  }).addTo(map);
  const dep = D.departamentos || [],
    max = Math.max(...dep.map((d) => d.atenciones));
  const burbujas = L.layerGroup(
    dep.map((d) =>
      L.circleMarker([d.lat, d.lng], {
        radius: 6 + 26 * Math.sqrt(d.atenciones / max),
        color: "#38BDF8",
        weight: 1.5,
        fillColor: "#2563EB",
        fillOpacity: 0.55,
      }).bindTooltip(
        `<b>${d.nombre}</b><br>${fmt(d.atenciones)} atenciones${REAL ? "" : " (datos simulados)"}`,
      ),
    ),
  ).addTo(map);
  const calor = L.heatLayer(
    dep.map((d) => [d.lat, d.lng, Math.sqrt(d.atenciones / max)]),
    {
      radius: 40,
      blur: 30,
      maxZoom: 7,
      gradient: {
        0.2: "#38BDF8",
        0.5: "#22C55E",
        0.8: "#F59E0B",
        1: "#EF4444",
      },
    },
  );
  L.control
    .layers(
      null,
      { "Burbujas por departamento": burbujas, "Mapa de calor": calor },
      { collapsed: false },
    )
    .addTo(map);
})();
