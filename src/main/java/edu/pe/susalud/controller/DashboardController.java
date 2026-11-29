package edu.pe.susalud.controller;

import edu.pe.susalud.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    private final DashboardService s;

    public DashboardController(DashboardService s) { this.s = s; }

    @GetMapping("/")
    public String vista(Model m) {
        m.addAttribute("kpi", s.indicadores());
        m.addAttribute("datos", s.graficos());
        return "dashboard";
    }
}
