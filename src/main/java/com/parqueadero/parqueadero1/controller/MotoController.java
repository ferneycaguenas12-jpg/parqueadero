package com.parqueadero.parqueadero1.controller;

import com.parqueadero.parqueadero1.dto.MotoFila;
import com.parqueadero.parqueadero1.dto.RegistroForm;
import com.parqueadero.parqueadero1.model.Enums;
import com.parqueadero.parqueadero1.repository.SuscripcionRepository;
import com.parqueadero.parqueadero1.service.MotoService;
import com.parqueadero.parqueadero1.service.RegistroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/motos")
public class MotoController {

    private final RegistroService registroService;
    private final MotoService motoService;
    private final SuscripcionRepository suscripcionRepository;

    @GetMapping
    public String lista(@RequestParam(defaultValue = "") String q, Model model) {
        LocalDate hoy = LocalDate.now();
        List<MotoFila> filas = suscripcionRepository.buscar(q.trim()).stream()
                .map(s -> MotoFila.de(s, hoy))
                .toList();
        long pausadas = filas.stream().filter(MotoFila::isPausada).count();
        model.addAttribute("filas", filas);
        model.addAttribute("activas", filas.size() - pausadas);
        model.addAttribute("pausadas", pausadas);
        model.addAttribute("q", q);
        return "motos";
    }

    @GetMapping("/nueva")
    public String formulario(Model model) {
        model.addAttribute("form", new RegistroForm());
        cargarListas(model);
        return "moto-form";
    }

    @PostMapping
    public String guardar(@Valid @ModelAttribute("form") RegistroForm form,
                          BindingResult result, Model model, RedirectAttributes ra) {
        if (!result.hasErrors()) {
            try {
                registroService.registrar(form);
                ra.addFlashAttribute("mensaje", "Moto registrada correctamente");
                return "redirect:/motos";
            } catch (IllegalArgumentException e) {
                result.reject("registro", e.getMessage());
            }
        }
        cargarListas(model);
        return "moto-form";
    }

    @PostMapping("/{id}/pausar")
    public String pausar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            motoService.pausar(id);
            ra.addFlashAttribute("mensaje", "Moto pausada. Ya no cuenta como activa ni como morosa.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/motos";
    }

    @PostMapping("/{id}/reactivar")
    public String reactivar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            motoService.reactivar(id);
            ra.addFlashAttribute("mensaje", "Moto reactivada. Su ciclo de cobro empieza hoy: registra el pago.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/motos";
    }

    private void cargarListas(Model model) {
        model.addAttribute("tipos", Enums.TipoPlan.values());
        model.addAttribute("metodos", Enums.MetodoPago.values());
    }
}