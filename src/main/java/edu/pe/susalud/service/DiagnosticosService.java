package edu.pe.susalud.service;

import edu.pe.susalud.model.Diagnostico;
import java.util.*;

public interface DiagnosticosService {
    Map<String, Object> graficos();
    List<Diagnostico> listar();
}
