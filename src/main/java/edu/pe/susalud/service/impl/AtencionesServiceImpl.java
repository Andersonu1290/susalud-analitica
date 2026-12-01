package edu.pe.susalud.service.impl;

import edu.pe.susalud.model.*;
import edu.pe.susalud.service.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.util.*;

@ConditionalOnProperty(name = "susalud.modo", havingValue = "DEMO", matchIfMissing = true)
@Service
public class AtencionesServiceImpl implements AtencionesService {
    public Map<String, Object> graficos(Filtro f) {
        Map<String, Object> g = new LinkedHashMap<>();
        g.put("evolucion", DemoData.evolucion(f));
        g.put("trimestre", DemoData.trimestre(f));
        g.put("tipo", DemoData.tipoAtencion(f));
        return g;
    }
    public List<Atencion> detalle(Filtro f) { return DemoData.detalle(f); }
    public List<String> meses() { return DemoData.MESES; }
    public List<String> departamentos() { return DemoData.DEP4; }
    public List<Clinica> clinicas() {
        return Arrays.stream(DemoData.CL).map(nombre -> new Clinica(nombre, nombre)).toList();
    }
}
