package com.parqueadero.parqueadero1.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@AllArgsConstructor
public class DetalleIngresos {
    private List<ResumenMes> resumenes;
    private List<LineaIngreso> lineas;
    private BigDecimal recaudadoMes;
    private BigDecimal devengadoMes;
}