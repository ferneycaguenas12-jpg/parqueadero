package com.parqueadero.parqueadero1.dto;

import com.parqueadero.parqueadero1.model.Cliente;
import com.parqueadero.parqueadero1.model.Enums;
import com.parqueadero.parqueadero1.model.Moto;
import com.parqueadero.parqueadero1.model.Suscripcion;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

@Getter
@AllArgsConstructor
public class MotoFila {
    private Long suscripcionId;
    private Long motoId;
    private String placa;
    private String cliente;
    private String telefono;
    private Enums.TipoPlan tipo;
    private LocalDate fechaIngreso;
    private LocalDate vencimiento;
    private BigDecimal valor;
    private String estado;
    private String clase;
    private long diasMora;
    private String whatsapp;
    private boolean pausada;
    private LocalDate fechaRetiro;

    public static MotoFila de(Suscripcion s, LocalDate hoy) {
        Moto m = s.getMoto();
        Cliente c = m.getCliente();
        LocalDate v = s.getFechaVencimiento();
        boolean pausada = m.getEstado() == Enums.EstadoMoto.RETIRADA;

        String estado;
        String clase;
        long mora = 0;
        if (pausada) {
            estado = "PAUSADA";
            clase = "paused";
        } else if (v.isBefore(hoy)) {
            estado = "MOROSO";
            clase = "danger";
            mora = ChronoUnit.DAYS.between(v, hoy);
        } else if (!v.isAfter(hoy.plusDays(3))) {
            estado = "POR VENCER";
            clase = "warning";
        } else {
            estado = "AL DÍA";
            clase = "success";
        }

        String wa = pausada ? null : enlaceWhatsapp(c, m.getPlaca(), v, estado);
        return new MotoFila(s.getId(), m.getId(), m.getPlaca(), c.getNombre(), c.getTelefono(),
                s.getTipo(), s.getFechaIngreso(), v, s.getValor(), estado, clase, mora, wa,
                pausada, m.getFechaRetiro());
    }

    private static String enlaceWhatsapp(Cliente c, String placa, LocalDate v, String estado) {
        if (c.getTelefono() == null) return null;
        String digitos = c.getTelefono().replaceAll("\\D", "");
        if (digitos.length() != 10) return null;
        String fecha = v.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String verbo = estado.equals("MOROSO") ? "venció" : "vence";
        String texto = "Hola " + c.getNombre() + ", el plan de parqueadero de su moto "
                + placa + " " + verbo + " el " + fecha + ". Por favor realice su pago. Gracias.";
        return "https://wa.me/57" + digitos + "?text="
                + URLEncoder.encode(texto, StandardCharsets.UTF_8);
    }
}