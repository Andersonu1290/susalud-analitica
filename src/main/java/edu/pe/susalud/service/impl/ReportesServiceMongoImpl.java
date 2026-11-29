package edu.pe.susalud.service.impl;

import edu.pe.susalud.model.*;
import edu.pe.susalud.service.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.util.*;

@ConditionalOnProperty(name = "susalud.modo", havingValue = "REAL")
@Service
public class ReportesServiceMongoImpl implements ReportesService {
    private final AnaliticaRepository r;
    public ReportesServiceMongoImpl(AnaliticaRepository r) { this.r = r; }
    public List<FilaReporte> filas(Filtro f) { return r.filas(f); }
    public List<String> meses() { return AnaliticaRepository.MESES; }
    public List<String> departamentos() { return r.departamentosNombres(); }
}
