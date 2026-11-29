package edu.pe.susalud.service.impl;

import edu.pe.susalud.model.*;
import edu.pe.susalud.service.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.util.*;

@ConditionalOnProperty(name = "susalud.modo", havingValue = "REAL")
@Service
public class DemografiaServiceMongoImpl implements DemografiaService {
    private final AnaliticaRepository r;
    public DemografiaServiceMongoImpl(AnaliticaRepository r) { this.r = r; }
    public Map<String, Object> graficos() {
        Map<String, Object> g = new LinkedHashMap<>();
        g.put("sexo", r.sexo());
        g.put("edad", r.edad());
        return g;
    }
    public List<Demografia> rangosOrdenados() {
        return r.demografia().stream().sorted(Comparator.comparingLong(Demografia::total).reversed()).toList();
    }
    public long totalAtenciones() { return r.demografia().stream().mapToLong(Demografia::total).sum(); }
}
