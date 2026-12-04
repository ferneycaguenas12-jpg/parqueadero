package com.parqueadero.parqueadero1.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class ResumenMes {
    private String mes;          // 2026-11
    private String etiqueta;     // Noviembre 2026
    private BigDecimal recaudado;
    private BigDecimal devengado;
}