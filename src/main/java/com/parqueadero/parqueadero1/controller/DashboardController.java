package com.parqueadero.parqueadero1.controller;

import com.parqueadero.parqueadero1.dto.MotoFila;
import com.parqueadero.parqueadero1.model.Enums.EstadoMoto;
import com.parqueadero.parqueadero1.model.Enums.EstadoPago;
import com.parqueadero.parqueadero1.repository.PagoRepository;
import com.parqueadero.parqueadero1.repository.SuscripcionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final SuscripcionRepository suscripcionRepository;
    private final PagoRepository pagoRepository;

    @GetMapping("/")
    public String dashboard(Model model) {
        LocalDate hoy = LocalDate.now();
        long activas = suscripcionRepository.contarPorEstadoMoto(EstadoMoto.ACTIVA);

        List<MotoFila> listaMorosos = suscripcionRepository.morosos(EstadoMoto.ACTIVA, hoy)
                .stream().map(s -> MotoFila.de(s, hoy))
                .sorted(Comparator.comparingLong(MotoFila::getDiasMora).reversed())
                .toList();

        List<MotoFila> listaPorVencer = suscripcionRepository
                .porVencer(EstadoMoto.ACTIVA, hoy, hoy.plusDays(3))
                .stream().map(s -> MotoFila.de(s, hoy))
                .sorted(Comparator.comparing(MotoFila::getVencimiento))
                .toList();

        model.addAttribute("alDia", activas - listaMorosos.size());
        model.addAttribute("morosos", listaMorosos.size());
        model.addAttribute("porVencer", listaPorVencer.size());
        model.addAttribute("listaMorosos", listaMorosos);
        model.addAttribute("listaPorVencer", listaPorVencer);
        model.addAttribute("ingresosMes",
                pagoRepository.sumarIngresos(hoy.withDayOfMonth(1), hoy, EstadoPago.CONFIRMADO));
        return "dashboard";
    }
}