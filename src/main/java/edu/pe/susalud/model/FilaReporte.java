package edu.pe.susalud.model;

public record FilaReporte(String periodo, String departamento, long atenciones, long pacientes,
                          double gasto, double liquidado) {}
