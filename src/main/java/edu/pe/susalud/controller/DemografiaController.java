package edu.pe.susalud.controller;

import edu.pe.susalud.service.DemografiaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DemografiaController {
    private final DemografiaService s;

    public DemografiaController(DemografiaService s) { this.s = s; }

    @GetMapping("/demografia")
    public String vista(Model m) {
        m.addAttribute("datos", s.graficos());
        m.addAttribute("rangos", s.rangosOrdenados());
        m.addAttribute("total", s.totalAtenciones());
        return "demografia";
    }
}
