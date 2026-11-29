package edu.pe.susalud.service.impl;

import edu.pe.susalud.model.*;
import edu.pe.susalud.service.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.util.*;

@ConditionalOnProperty(name = "susalud.modo", havingValue = "DEMO", matchIfMissing = true)
@Service
public class GeografiaServiceImpl implements GeografiaService {
    public Map<String, Object> graficos() {
        Map<String, Object> g = new LinkedHashMap<>();
        g.put("departamentos", DemoData.departamentos());
        g.put("ranking", DemoData.deptosGrafico(10));
        return g;
    }
    public List<Departamento> ranking() { return DemoData.departamentos(); }
}
