package edu.pe.susalud.service;

import edu.pe.susalud.model.Indicadores;
import java.util.Map;

public interface DashboardService {
    Indicadores indicadores();
    Map<String, Object> graficos();
}
