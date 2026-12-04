package com.parqueadero.parqueadero1.dto;

import com.parqueadero.parqueadero1.model.Enums;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class LineaIngreso {
    private String placa;
    private String cliente;
    private LocalDate fechaPago;
    private LocalDate desde;
    private LocalDate hasta;
    private BigDecimal monto;
    private BigDecimal parteMes;
    private Enums.MetodoPago metodo;
}