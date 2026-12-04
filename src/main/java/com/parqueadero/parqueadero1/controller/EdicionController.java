package com.parqueadero.parqueadero1.controller;

import com.parqueadero.parqueadero1.dto.EdicionForm;
import com.parqueadero.parqueadero1.model.Enums;
import com.parqueadero.parqueadero1.model.Pago;
import com.parqueadero.parqueadero1.repository.PagoRepository;
import com.parqueadero.parqueadero1.service.EdicionService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/editar")
public class EdicionController {

    private final EdicionService edicionService;
    private final PagoRepository pagoRepository;

    @GetMapping("/{id}")
    public String formulario(@PathVariable Long id, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("form", edicionService.cargar(id));
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/motos";
        }
        cargarVista(id, model);
        return "editar-form";
    }

    @PostMapping("/{id}")
    public String guardar(@PathVariable Long id,
                          @Valid @ModelAttribute("form") EdicionForm form,
                          BindingResult result, Model model, RedirectAttributes ra) {
        if (!result.hasErrors()) {
            try {
                edicionService.actualizar(id, form);
                ra.addFlashAttribute("mensaje", "Registro actualizado correctamente");
                return "redirect:/motos";
            } catch (IllegalArgumentException e) {
                result.reject("edicion", e.getMessage());
            }
        }
        cargarVista(id, model);
        return "editar-form";
    }

    @PostMapping("/{id}/pagos/{pagoId}/anular")
    public String anular(@PathVariable Long id, @PathVariable Long pagoId, RedirectAttributes ra) {
        try {
            edicionService.anularPago(id, pagoId);
            ra.addFlashAttribute("mensaje", "Pago anulado. El vencimiento volvió a la fecha anterior.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/editar/" + id;
    }

    private void cargarVista(Long id, Model model) {
        List<Pago> pagos = pagoRepository.findBySuscripcionIdOrderByIdDesc(id);
        Long ultimoPagoId = pagos.stream()
                .filter(p -> p.getEstado() == Enums.EstadoPago.CONFIRMADO)
                .map(Pago::getId)
                .findFirst()
                .orElse(null);
        model.addAttribute("suscripcionId", id);
        model.addAttribute("tipos", Enums.TipoPlan.values());
        model.addAttribute("pagos", pagos);
        model.addAttribute("ultimoPagoId", ultimoPagoId);
    }
}