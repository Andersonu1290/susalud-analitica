package edu.pe.susalud.service.impl;

import edu.pe.susalud.model.*;
import edu.pe.susalud.service.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.util.*;

@ConditionalOnProperty(name = "susalud.modo", havingValue = "REAL")
@Service
public class DiagnosticosServiceMongoImpl implements DiagnosticosService {
    private final AnaliticaRepository r;
    public DiagnosticosServiceMongoImpl(AnaliticaRepository r) { this.r = r; }
    public Map<String, Object> graficos(String departamento) {
        Map<String, Object> g = new LinkedHashMap<>();
        g.put("ranking", r.topDiagnosticos(10, departamento));
        g.put("distribucion", r.distribucionDx(departamento));
        g.put("evolucion", r.evolucionDx(departamento));
        return g;
    }
    public List<Diagnostico> listar(String departamento) { return r.diagnosticos(departamento); }
    public List<String> departamentosConDiagnosticos() { return r.departamentosConDiagnosticos(); }
}
