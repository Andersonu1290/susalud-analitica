package edu.pe.susalud.controller;

import edu.pe.susalud.service.DiagnosticosService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Controller
public class DiagnosticosController {
    private final DiagnosticosService s;

    public DiagnosticosController(DiagnosticosService s) { this.s = s; }

    @GetMapping("/diagnosticos")
    public String vista(
            @RequestParam(name = "departamento", required = false) String departamento,
            Model m) {
        var departamentos = s.departamentosConDiagnosticos();
        String seleccionado = departamento;
        if (seleccionado == null && !departamentos.isEmpty()) {
            seleccionado = departamentos.get(0);
        }
        if (seleccionado != null && !departamentos.contains(seleccionado)) {
            throw new ResponseStatusException(BAD_REQUEST, "Departamento no válido");
        }
        m.addAttribute("departamentosDx", departamentos);
        m.addAttribute("departamentoDx", seleccionado);
        m.addAttribute("datos", s.graficos(seleccionado));
        m.addAttribute("filas", s.listar());
        return "diagnosticos";
    }
}
