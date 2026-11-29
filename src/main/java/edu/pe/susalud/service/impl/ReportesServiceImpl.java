package edu.pe.susalud.service.impl;

import edu.pe.susalud.model.*;
import edu.pe.susalud.service.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.util.*;

@ConditionalOnProperty(name = "susalud.modo", havingValue = "DEMO", matchIfMissing = true)
@Service
public class ReportesServiceImpl implements ReportesService {
    public List<FilaReporte> filas(Filtro f) { return DemoData.filas(f); }
    public List<String> meses() { return DemoData.MESES; }
    public List<String> departamentos() { return DemoData.DEP4; }
}
