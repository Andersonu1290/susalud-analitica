package edu.pe.susalud.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAdvice {
    @Value("${susalud.modo:DEMO}")
    private String modo;

    @ModelAttribute("modo")
    public String modo() { return modo; }
}
