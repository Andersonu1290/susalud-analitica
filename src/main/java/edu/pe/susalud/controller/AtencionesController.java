package edu.pe.susalud.controller;

import edu.pe.susalud.model.Filtro;
import edu.pe.susalud.service.AtencionesService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AtencionesController {
    private final AtencionesService s;

    public AtencionesController(AtencionesService s) { this.s = s; }

    @GetMapping("/atenciones")
    public String vista(@RequestParam(name = "desde", required = false) Integer desde,
                        @RequestParam(name = "hasta", required = false) Integer hasta,
                        @RequestParam(name = "depto", required = false) String depto,
                        @RequestParam(name = "clinica", required = false) String clinica, Model m) {
        Filtro f = Filtro.de(desde, hasta, depto, clinica);
        m.addAttribute("f", f);
        m.addAttribute("datos", s.graficos(f));
        m.addAttribute("filas", s.detalle(f));
        m.addAttribute("meses", s.meses());
        m.addAttribute("departamentos", s.departamentos());
        m.addAttribute("clinicas", s.clinicas());
        return "atenciones";
    }
}
