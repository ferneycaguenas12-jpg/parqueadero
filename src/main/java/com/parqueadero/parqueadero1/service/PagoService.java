package com.parqueadero.parqueadero1.service;

import com.parqueadero.parqueadero1.model.Enums;
import com.parqueadero.parqueadero1.model.Pago;
import com.parqueadero.parqueadero1.model.Suscripcion;
import com.parqueadero.parqueadero1.repository.PagoRepository;
import com.parqueadero.parqueadero1.repository.SuscripcionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class PagoService {

    private final SuscripcionRepository suscripcionRepository;
    private final PagoRepository pagoRepository;

    @Transactional
    public Pago registrarPago(Long suscripcionId, int cantidad, BigDecimal monto,
                              Enums.MetodoPago metodo, String referencia) {
        return registrarPago(suscripcionId, cantidad, monto, metodo, referencia, LocalDate.now());
    }

    @Transactional
    public Pago registrarPago(Long suscripcionId, int cantidad, BigDecimal monto,
                              Enums.MetodoPago metodo, String referencia, LocalDate fechaPago) {
        if (cantidad < 1) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }
        LocalDate fecha = fechaPago == null ? LocalDate.now() : fechaPago;
        if (fecha.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha del pago no puede ser futura");
        }

        Suscripcion s = suscripcionRepository.findById(suscripcionId)
                .orElseThrow(() -> new IllegalArgumentException("Suscripción no encontrada"));

        if (s.getMoto().getEstado() == Enums.EstadoMoto.RETIRADA) {
            throw new IllegalArgumentException(
                    "La moto está pausada. Reactívala antes de registrar pagos.");
        }

        LocalDate desde = s.getFechaVencimiento();
        LocalDate hasta = switch (s.getTipo()) {
            case MENSUAL -> desde.plusMonths(cantidad);
            case SEMANAL -> desde.plusWeeks(cantidad);
            case DIARIO -> desde.plusDays(cantidad);
        };

        Pago pago = new Pago();
        pago.setSuscripcion(s);
        pago.setMonto(monto);
        pago.setFecha(fecha);
        pago.setMetodo(metodo);
        pago.setReferencia(referencia);
        pago.setEstado(Enums.EstadoPago.CONFIRMADO);
        pago.setPeriodoDesde(desde);
        pago.setPeriodoHasta(hasta);

        s.setFechaVencimiento(hasta);
        return pagoRepository.save(pago);
    }
}