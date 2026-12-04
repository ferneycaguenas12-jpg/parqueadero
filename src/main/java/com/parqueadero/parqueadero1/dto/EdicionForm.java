package com.parqueadero.parqueadero1.dto;

import com.parqueadero.parqueadero1.model.Enums;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter
public class EdicionForm {
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;
    private String telefono;
    private String documento;

    @NotBlank(message = "La placa es obligatoria")
    private String placa;

    @NotNull(message = "Elige el tipo de plan")
    private Enums.TipoPlan tipo;

    @NotNull(message = "La fecha de ingreso es obligatoria")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaIngreso;

    @NotNull(message = "La fecha de vencimiento es obligatoria")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaVencimiento;

    @NotNull(message = "El valor es obligatorio")
    @Positive(message = "El valor debe ser mayor a 0")
    private BigDecimal valor;
}