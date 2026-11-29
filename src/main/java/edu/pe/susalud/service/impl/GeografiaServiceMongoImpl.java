package edu.pe.susalud.service.impl;

import edu.pe.susalud.model.*;
import edu.pe.susalud.service.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.util.*;

@ConditionalOnProperty(name = "susalud.modo", havingValue = "REAL")
@Service
public class GeografiaServiceMongoImpl implements GeografiaService {
    private final AnaliticaRepository r;
    public GeografiaServiceMongoImpl(AnaliticaRepository r) { this.r = r; }
    public Map<String, Object> graficos() {
        Map<String, Object> g = new LinkedHashMap<>();
        g.put("departamentos", r.departamentos());
        g.put("ranking", r.deptosGrafico(10));
        return g;
    }
    public List<Departamento> ranking() { return r.departamentos(); }
}
