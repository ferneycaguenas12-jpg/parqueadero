package com.parqueadero.parqueadero1.service;

import com.parqueadero.parqueadero1.dto.DetalleIngresos;
import com.parqueadero.parqueadero1.dto.LineaIngreso;
import com.parqueadero.parqueadero1.dto.ResumenMes;
import com.parqueadero.parqueadero1.model.Enums;
import com.parqueadero.parqueadero1.model.Moto;
import com.parqueadero.parqueadero1.model.Pago;
import com.parqueadero.parqueadero1.repository.PagoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class IngresosService {

    private final PagoRepository pagoRepository;

    @Transactional(readOnly = true)
    public ResumenMes resumenDe(YearMonth ym) {
        return resumen(pagoRepository.confirmadosConDetalle(Enums.EstadoPago.CONFIRMADO), ym);
    }

    @Transactional(readOnly = true)
    public DetalleIngresos detalle(YearMonth ym) {
        List<Pago> pagos = pagoRepository.confirmadosConDetalle(Enums.EstadoPago.CONFIRMADO);

        // Rango de meses con movimiento (máximo 24 meses hacia atrás)
        YearMonth minimo = ym;
        YearMonth maximo = ym;
        for (Pago p : pagos) {
            for (YearMonth x : List.of(YearMonth.from(p.getFecha()),
                    YearMonth.from(p.getPeriodoDesde()),
                    YearMonth.from(p.getPeriodoHasta().minusDays(1)))) {
                if (x.isBefore(minimo)) minimo = x;
                if (x.isAfter(maximo)) maximo = x;
            }
        }
        if (ChronoUnit.MONTHS.between(minimo, maximo) > 23) {
            minimo = maximo.minusMonths(23);
        }

        List<ResumenMes> resumenes = new ArrayList<>();
        for (YearMonth x = maximo; !x.isBefore(minimo); x = x.minusMonths(1)) {
            resumenes.add(resumen(pagos, x));
        }

        List<LineaIngreso> lineas = new ArrayList<>();
        for (Pago p : pagos) {
            BigDecimal parte = parte(p, ym);
            boolean pagadoEnMes = YearMonth.from(p.getFecha()).equals(ym);
            if (pagadoEnMes || parte.signum() > 0) {
                Moto m = p.getSuscripcion().getMoto();
                lineas.add(new LineaIngreso(m.getPlaca(), m.getCliente().getNombre(),
                        p.getFecha(), p.getPeriodoDesde(), p.getPeriodoHasta(), p.getMonto(),
                        parte.setScale(0, RoundingMode.HALF_UP), p.getMetodo()));
            }
        }

        ResumenMes actual = resumen(pagos, ym);
        return new DetalleIngresos(resumenes, lineas, actual.getRecaudado(), actual.getDevengado());
    }

    public static String etiqueta(YearMonth ym) {
        String mes = ym.getMonth().getDisplayName(TextStyle.FULL, new Locale("es", "CO"));
        return Character.toUpperCase(mes.charAt(0)) + mes.substring(1) + " " + ym.getYear();
    }

    private ResumenMes resumen(List<Pago> pagos, YearMonth ym) {
        BigDecimal recaudado = BigDecimal.ZERO;
        BigDecimal devengado = BigDecimal.ZERO;
        for (Pago p : pagos) {
            if (YearMonth.from(p.getFecha()).equals(ym)) {
                recaudado = recaudado.add(p.getMonto());
            }
            devengado = devengado.add(parte(p, ym));
        }
        return new ResumenMes(ym.toString(), etiqueta(ym), recaudado,
                devengado.setScale(0, RoundingMode.HALF_UP));
    }

    // Parte del pago que corresponde a los días de ese mes (el periodo es [desde, hasta))
    private BigDecimal parte(Pago p, YearMonth ym) {
        LocalDate desde = p.getPeriodoDesde();
        LocalDate hasta = p.getPeriodoHasta();
        long total = ChronoUnit.DAYS.between(desde, hasta);
        if (total <= 0) {
            return YearMonth.from(desde).equals(ym) ? p.getMonto() : BigDecimal.ZERO;
        }
        LocalDate inicioMes = ym.atDay(1);
        LocalDate inicioSiguiente = ym.plusMonths(1).atDay(1);
        LocalDate a = desde.isAfter(inicioMes) ? desde : inicioMes;
        LocalDate b = hasta.isBefore(inicioSiguiente) ? hasta : inicioSiguiente;
        long dias = ChronoUnit.DAYS.between(a, b);
        if (dias <= 0) {
            return BigDecimal.ZERO;
        }
        return p.getMonto().multiply(BigDecimal.valueOf(dias))
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }
}