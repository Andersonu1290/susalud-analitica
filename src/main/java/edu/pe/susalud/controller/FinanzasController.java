package edu.pe.susalud.controller;

import edu.pe.susalud.service.FinanzasService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FinanzasController {
    private final FinanzasService s;

    public FinanzasController(FinanzasService s) { this.s = s; }

    @GetMapping("/finanzas")
    public String vista(Model m) {
        m.addAttribute("kpi", s.indicadores());
        m.addAttribute("datos", s.graficos());
        m.addAttribute("ranking", s.ranking());
        return "finanzas";
    }
}
