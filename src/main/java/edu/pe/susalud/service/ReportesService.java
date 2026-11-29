package edu.pe.susalud.service;

import edu.pe.susalud.model.*;
import java.util.*;

public interface ReportesService {
    List<FilaReporte> filas(Filtro f);
    List<String> meses();
    List<String> departamentos();
}
