package edu.pe.susalud.service;

import edu.pe.susalud.model.Diagnostico;
import java.util.*;

public interface DiagnosticosService {
    Map<String, Object> graficos(String departamento);
    List<Diagnostico> listar(String departamento);
    List<String> departamentosConDiagnosticos();
}
