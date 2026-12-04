package com.parqueadero.parqueadero1.controller;

import com.parqueadero.parqueadero1.dto.DetalleIngresos;
import com.parqueadero.parqueadero1.service.IngresosService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;

@Controller
@RequiredArgsConstructor
public class IngresosController {

    private final IngresosService ingresosService;

    @GetMapping("/ingresos")
    public String ingresos(@RequestParam(required = false) String mes, Model model) {
        YearMonth ym;
        try {
            ym = (mes == null || mes.isBlank()) ? YearMonth.now() : YearMonth.parse(mes);
        } catch (DateTimeParseException e) {
            ym = YearMonth.now();
        }

        DetalleIngresos detalle = ingresosService.detalle(ym);
        model.addAttribute("mes", ym.toString());
        model.addAttribute("etiqueta", IngresosService.etiqueta(ym));
        model.addAttribute("anterior", ym.minusMonths(1).toString());
        model.addAttribute("siguiente", ym.plusMonths(1).toString());
        model.addAttribute("detalle", detalle);
        return "ingresos";
    }
}