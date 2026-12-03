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
public class Pago {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "suscripcion_id")
    private Suscripcion suscripcion;

    private BigDecimal monto;
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    private Enums.MetodoPago metodo;

    private String referencia;

    @Enumerated(EnumType.STRING)
    private Enums.EstadoPago estado = Enums.EstadoPago.CONFIRMADO;

    private LocalDate periodoDesde;
    private LocalDate periodoHasta;
}
