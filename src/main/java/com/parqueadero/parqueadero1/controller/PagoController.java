package com.parqueadero.parqueadero1.controller;

import com.parqueadero.parqueadero1.model.Enums;
import com.parqueadero.parqueadero1.model.Suscripcion;
import com.parqueadero.parqueadero1.repository.SuscripcionRepository;
import com.parqueadero.parqueadero1.service.PagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
@RequestMapping("/pagos")
public class PagoController {

    private final SuscripcionRepository suscripcionRepository;
    private final PagoService pagoService;

    @GetMapping("/nuevo")
    public String formulario(@RequestParam Long suscripcionId, Model model) {
        Suscripcion s = suscripcionRepository.findById(suscripcionId)
                .orElseThrow(() -> new IllegalArgumentException("Suscripción no encontrada"));
        model.addAttribute("s", s);
        model.addAttribute("metodos", Enums.MetodoPago.values());
        model.addAttribute("hoy", LocalDate.now());
        return "pago-form";
    }

    @PostMapping
    public String guardar(@RequestParam Long suscripcionId,
                          @RequestParam int cantidad,
                          @RequestParam Enums.MetodoPago metodo,
                          @RequestParam(required = false) String referencia,
                          @RequestParam(required = false)
                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaPago,
                          RedirectAttributes ra) {
        try {
            Suscripcion s = suscripcionRepository.findById(suscripcionId)
                    .orElseThrow(() -> new IllegalArgumentException("Suscripción no encontrada"));
            BigDecimal monto = s.getValor().multiply(BigDecimal.valueOf(cantidad));
            pagoService.registrarPago(suscripcionId, cantidad, monto, metodo, referencia, fechaPago);
            ra.addFlashAttribute("mensaje", "Pago registrado correctamente");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/motos";
    }
}