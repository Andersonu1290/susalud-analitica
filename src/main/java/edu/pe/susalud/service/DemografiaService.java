package edu.pe.susalud.service;

import edu.pe.susalud.model.Demografia;
import java.util.*;

public interface DemografiaService {
    Map<String, Object> graficos();
    List<Demografia> rangosOrdenados();
    long totalAtenciones();
}
