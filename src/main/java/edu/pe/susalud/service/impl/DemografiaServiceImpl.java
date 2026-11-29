package edu.pe.susalud.service.impl;

import edu.pe.susalud.model.*;
import edu.pe.susalud.service.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.util.*;

@ConditionalOnProperty(name = "susalud.modo", havingValue = "DEMO", matchIfMissing = true)
@Service
public class DemografiaServiceImpl implements DemografiaService {
    public Map<String, Object> graficos() {
        Map<String, Object> g = new LinkedHashMap<>();
        g.put("sexo", DemoData.sexo());
        g.put("edad", DemoData.edad());
        return g;
    }
    public List<Demografia> rangosOrdenados() {
        return DemoData.demografia().stream().sorted(Comparator.comparingLong(Demografia::total).reversed()).toList();
    }
    public long totalAtenciones() { return DemoData.TOTAL; }
}
