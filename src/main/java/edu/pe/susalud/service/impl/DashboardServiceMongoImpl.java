package edu.pe.susalud.service.impl;

import edu.pe.susalud.model.*;
import edu.pe.susalud.service.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.util.*;

@ConditionalOnProperty(name = "susalud.modo", havingValue = "REAL")
@Service
public class DashboardServiceMongoImpl implements DashboardService {
    private final AnaliticaRepository r;
    public DashboardServiceMongoImpl(AnaliticaRepository r) { this.r = r; }
    public Indicadores indicadores() { return r.indicadores(); }
    public Map<String, Object> graficos() {
        Map<String, Object> g = new LinkedHashMap<>();
        g.put("evolucion", r.evolucion(Filtro.todos()));
        g.put("sexo", r.sexo());
        g.put("edad", r.edad());
        g.put("top10", r.topDiagnosticos(10));
        g.put("deptos", r.deptosGrafico(10));
        g.put("finanzas", r.finanzasMensual(Filtro.todos()));
        return g;
    }
}
