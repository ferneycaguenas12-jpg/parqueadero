package com.parqueadero.parqueadero1.service;

import com.parqueadero.parqueadero1.dto.EdicionForm;
import com.parqueadero.parqueadero1.model.Cliente;
import com.parqueadero.parqueadero1.model.Enums;
import com.parqueadero.parqueadero1.model.Moto;
import com.parqueadero.parqueadero1.model.Pago;
import com.parqueadero.parqueadero1.model.Suscripcion;
import com.parqueadero.parqueadero1.repository.MotoRepository;
import com.parqueadero.parqueadero1.repository.PagoRepository;
import com.parqueadero.parqueadero1.repository.SuscripcionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EdicionService {

    private final SuscripcionRepository suscripcionRepository;
    private final MotoRepository motoRepository;
    private final PagoRepository pagoRepository;

    @Transactional(readOnly = true)
    public EdicionForm cargar(Long suscripcionId) {
        Suscripcion s = buscar(suscripcionId);
        Moto m = s.getMoto();
        Cliente c = m.getCliente();

        EdicionForm f = new EdicionForm();
        f.setNombre(c.getNombre());
        f.setTelefono(c.getTelefono());
        f.setDocumento(c.getDocumento());
        f.setPlaca(m.getPlaca());
        f.setTipo(s.getTipo());
        f.setFechaIngreso(s.getFechaIngreso());
        f.setFechaVencimiento(s.getFechaVencimiento());
        f.setValor(s.getValor());
        return f;
    }

    @Transactional
    public void actualizar(Long suscripcionId, EdicionForm f) {
        Suscripcion s = buscar(suscripcionId);
        Moto m = s.getMoto();
        Cliente c = m.getCliente();

        String placa = f.getPlaca().trim().toUpperCase();
        motoRepository.findByPlaca(placa).ifPresent(otra -> {
            if (!otra.getId().equals(m.getId())) {
                throw new IllegalArgumentException("Ya existe otra moto con la placa " + placa);
            }
        });
        if (f.getFechaVencimiento().isBefore(f.getFechaIngreso())) {
            throw new IllegalArgumentException(
                    "El vencimiento no puede ser anterior a la fecha de ingreso");
        }

        c.setNombre(f.getNombre().trim());
        c.setTelefono(f.getTelefono() == null || f.getTelefono().isBlank()
                ? null : f.getTelefono().replaceAll("\\D", ""));
        c.setDocumento(f.getDocumento());
        m.setPlaca(placa);
        s.setTipo(f.getTipo());
        s.setFechaIngreso(f.getFechaIngreso());
        s.setFechaVencimiento(f.getFechaVencimiento());
        s.setValor(f.getValor());
    }

    @Transactional
    public void anularPago(Long suscripcionId, Long pagoId) {
        Pago p = pagoRepository.findById(pagoId)
                .orElseThrow(() -> new IllegalArgumentException("Pago no encontrado"));
        Suscripcion s = p.getSuscripcion();

        if (!s.getId().equals(suscripcionId)) {
            throw new IllegalArgumentException("El pago no pertenece a este registro");
        }
        if (p.getEstado() != Enums.EstadoPago.CONFIRMADO) {
            throw new IllegalArgumentException("Ese pago ya estaba anulado");
        }
        if (!p.getPeriodoHasta().equals(s.getFechaVencimiento())) {
            throw new IllegalArgumentException(
                    "Solo se puede anular el último pago, y el vencimiento no debe haberse "
                            + "cambiado a mano después. Anula primero los pagos más recientes.");
        }

        p.setEstado(Enums.EstadoPago.RECHAZADO);   // se muestra como "ANULADO"
        s.setFechaVencimiento(p.getPeriodoDesde());
    }

    private Suscripcion buscar(Long id) {
        return suscripcionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Registro no encontrado"));
    }
}