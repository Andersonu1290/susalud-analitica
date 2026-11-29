package edu.pe.susalud.controller;

import edu.pe.susalud.service.DiagnosticosService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DiagnosticosController {
    private final DiagnosticosService s;

    public DiagnosticosController(DiagnosticosService s) { this.s = s; }

    @GetMapping("/diagnosticos")
    public String vista(Model m) {
        m.addAttribute("datos", s.graficos());
        m.addAttribute("filas", s.listar());
        return "diagnosticos";
    }
}
