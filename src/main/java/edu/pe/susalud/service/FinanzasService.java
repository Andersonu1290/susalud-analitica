package edu.pe.susalud.service;

import edu.pe.susalud.model.*;
import java.util.*;

public interface FinanzasService {
    Indicadores indicadores();
    Map<String, Object> graficos();
    List<Finanzas> ranking();
}
