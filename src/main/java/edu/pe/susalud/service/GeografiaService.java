package edu.pe.susalud.service;

import edu.pe.susalud.model.Departamento;
import java.util.*;

public interface GeografiaService {
    Map<String, Object> graficos();
    List<Departamento> ranking();
}
