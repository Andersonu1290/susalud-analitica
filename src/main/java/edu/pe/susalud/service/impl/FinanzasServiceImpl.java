package edu.pe.susalud.service.impl;

import edu.pe.susalud.model.*;
import edu.pe.susalud.service.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.util.*;

@ConditionalOnProperty(name = "susalud.modo", havingValue = "DEMO", matchIfMissing = true)
@Service
public class FinanzasServiceImpl implements FinanzasService {
    public Indicadores indicadores() { return DemoData.indicadores(); }
    public Map<String, Object> graficos() {
        Map<String, Object> g = new LinkedHashMap<>();
        g.put("comparacion", DemoData.finanzasMensual());
        g.put("evolucion", DemoData.gastoEvolucion());
        g.put("ranking", DemoData.clinicasGrafico());
        return g;
    }
    public List<Finanzas> ranking() { return DemoData.clinicas(); }
}
