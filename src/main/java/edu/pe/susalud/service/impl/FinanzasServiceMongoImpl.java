package edu.pe.susalud.service.impl;

import edu.pe.susalud.model.*;
import edu.pe.susalud.service.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.util.*;

@ConditionalOnProperty(name = "susalud.modo", havingValue = "REAL")
@Service
public class FinanzasServiceMongoImpl implements FinanzasService {
    private final AnaliticaRepository r;
    public FinanzasServiceMongoImpl(AnaliticaRepository r) { this.r = r; }
    public Indicadores indicadores() { return r.indicadores(); }
    public Map<String, Object> graficos() {
        Map<String, Object> g = new LinkedHashMap<>();
        g.put("comparacion", r.finanzasMensual(Filtro.todos()));
        g.put("evolucion", r.gastoEvolucion());
        g.put("ranking", r.clinicasGrafico());
        return g;
    }
    public List<Finanzas> ranking() { return r.clinicas(); }
}
