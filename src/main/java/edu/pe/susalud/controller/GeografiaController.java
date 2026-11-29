package edu.pe.susalud.controller;

import edu.pe.susalud.service.GeografiaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class GeografiaController {
    private final GeografiaService s;

    public GeografiaController(GeografiaService s) { this.s = s; }

    @GetMapping("/geografia")
    public String vista(Model m) {
        var ranking = s.ranking();
        m.addAttribute("datos", s.graficos());
        m.addAttribute("ranking", ranking);
        m.addAttribute("total", ranking.stream().mapToLong(d -> d.atenciones()).sum());
        return "geografia";
    }
}
