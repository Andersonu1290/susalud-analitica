package edu.pe.susalud.service.impl;

import edu.pe.susalud.model.*;
import edu.pe.susalud.service.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.util.*;

@ConditionalOnProperty(name = "susalud.modo", havingValue = "REAL")
@Service
public class AtencionesServiceMongoImpl implements AtencionesService {
    
    // Lista de meses que el frontend necesita para dibujar los filtros y gráficos
    private static final List<String> MESES_LISTA = List.of("Ene","Feb","Mar","Abr","May","Jun","Jul","Ago","Sep","Oct","Nov","Dic");
    
    private final AnaliticaRepository r;
    
    public AtencionesServiceMongoImpl(AnaliticaRepository r) { 
        this.r = r; 
    }
    
    public Map<String, Object> graficos(Filtro f) {
        Map<String, Object> g = new LinkedHashMap<>();
        g.put("evolucion", r.evolucion(f));
        g.put("trimestre", r.trimestre(f));
        g.put("tipo", r.tipo(f));
        return g;
    }
    
    public List<Atencion> detalle(Filtro f) { 
        return r.detalle(f); 
    }
    
    public List<String> meses() { 
        return MESES_LISTA; 
    }
    
    public List<String> departamentos() { 
        return r.departamentosNombres(); 
    }
    
    public List<String> clinicas() { 
        return r.clinicasNombres(); 
    }
}