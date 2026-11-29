package edu.pe.susalud.controller;

import edu.pe.susalud.model.Filtro;
import edu.pe.susalud.service.ReportesService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ReportesController {
    private final ReportesService s;

    public ReportesController(ReportesService s) { this.s = s; }

    @GetMapping("/reportes")
    public String vista(@RequestParam(name = "desde", required = false) Integer desde,
                        @RequestParam(name = "hasta", required = false) Integer hasta,
                        @RequestParam(name = "depto", required = false) String depto, Model m) {
        Filtro f = Filtro.de(desde, hasta, depto, null);
        m.addAttribute("f", f);
        m.addAttribute("filas", s.filas(f));
        m.addAttribute("meses", s.meses());
        m.addAttribute("departamentos", s.departamentos());
        return "reportes";
    }
}
