package edu.pe.susalud.service;

import edu.pe.susalud.model.*;
import java.util.*;

public interface AtencionesService {
    Map<String, Object> graficos(Filtro f);
    List<Atencion> detalle(Filtro f);
    List<String> meses();
    List<String> departamentos();
    List<Clinica> clinicas();
}
