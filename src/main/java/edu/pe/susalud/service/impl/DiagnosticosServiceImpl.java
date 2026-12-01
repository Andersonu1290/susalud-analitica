package edu.pe.susalud.service.impl;

import edu.pe.susalud.model.*;
import edu.pe.susalud.service.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.util.*;

@ConditionalOnProperty(name = "susalud.modo", havingValue = "DEMO", matchIfMissing = true)
@Service
public class DiagnosticosServiceImpl implements DiagnosticosService {
    public Map<String, Object> graficos(String departamento) {
        Map<String, Object> g = new LinkedHashMap<>();
        g.put("ranking", DemoData.topDiagnosticos(10));
        g.put("distribucion", DemoData.distribucionDx());
        g.put("evolucion", DemoData.evolucionDx());
        return g;
    }
    public List<Diagnostico> listar(String departamento) { return DemoData.diagnosticos(); }
    public List<String> departamentosConDiagnosticos() { return List.of(); }
}
