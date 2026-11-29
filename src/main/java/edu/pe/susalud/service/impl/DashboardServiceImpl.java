package edu.pe.susalud.service.impl;

import edu.pe.susalud.model.*;
import edu.pe.susalud.service.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.util.*;

@ConditionalOnProperty(name = "susalud.modo", havingValue = "DEMO", matchIfMissing = true)
@Service
public class DashboardServiceImpl implements DashboardService {
    public Indicadores indicadores() {
        return DemoData.indicadores();
    }

    public Map<String, Object> graficos() {
        Map<String, Object> g = new LinkedHashMap<>();
        g.put("evolucion", DemoData.evolucion());
        g.put("sexo", DemoData.sexo());
        g.put("edad", DemoData.edad());
        g.put("top10", DemoData.topDiagnosticos(10));
        g.put("deptos", DemoData.deptosGrafico(10));
        g.put("finanzas", DemoData.finanzasMensual());
        return g;
    }
}