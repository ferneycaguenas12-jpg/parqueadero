package com.parqueadero.parqueadero1.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Suscripcion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "moto_id")
    private Moto moto;

    @Enumerated(EnumType.STRING)
    private Enums.TipoPlan tipo;

    private LocalDate fechaIngreso;
    private LocalDate fechaVencimiento;
    private BigDecimal valor;
}
