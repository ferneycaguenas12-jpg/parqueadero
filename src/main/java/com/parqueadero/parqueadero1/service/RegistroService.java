package com.parqueadero.parqueadero1.service;

import com.parqueadero.parqueadero1.dto.RegistroForm;
import com.parqueadero.parqueadero1.model.Cliente;
import com.parqueadero.parqueadero1.model.Enums;
import com.parqueadero.parqueadero1.model.Moto;
import com.parqueadero.parqueadero1.model.Suscripcion;
import com.parqueadero.parqueadero1.repository.ClienteRepository;
import com.parqueadero.parqueadero1.repository.MotoRepository;
import com.parqueadero.parqueadero1.repository.SuscripcionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class RegistroService {

    private final ClienteRepository clienteRepository;
    private final MotoRepository motoRepository;
    private final SuscripcionRepository suscripcionRepository;
    private final PagoService pagoService;

    @Transactional
    public Moto registrar(RegistroForm f) {
        String placa = f.getPlaca().trim().toUpperCase();

        motoRepository.findByPlaca(placa).ifPresent(existente -> {
            throw new IllegalArgumentException(existente.getEstado() == Enums.EstadoMoto.RETIRADA
                    ? "La moto " + placa + " está pausada. Reactívala desde la lista de motos."
                    : "Ya existe una moto con la placa " + placa);
        });

        Cliente c = new Cliente();
        c.setNombre(f.getNombre().trim());
        // Solo dígitos: así la búsqueda y el enlace de WhatsApp siempre funcionan
        c.setTelefono(f.getTelefono() == null ? null : f.getTelefono().replaceAll("\\D", ""));
        c.setDocumento(f.getDocumento());
        clienteRepository.save(c);

        Moto m = new Moto();
        m.setPlaca(placa);
        m.setCliente(c);
        m.setEstado(Enums.EstadoMoto.ACTIVA);
        motoRepository.save(m);

        Suscripcion s = new Suscripcion();
        s.setMoto(m);
        s.setTipo(f.getTipo());
        s.setFechaIngreso(f.getFechaIngreso());
        s.setFechaVencimiento(f.getFechaIngreso()); // el primer pago la extiende
        s.setValor(f.getValor());
        suscripcionRepository.save(s);

        BigDecimal monto = f.getValor().multiply(BigDecimal.valueOf(f.getCantidad()));
        pagoService.registrarPago(s.getId(), f.getCantidad(), monto,
                f.getMetodo(), f.getReferencia(), f.getFechaPago());
        return m;
    }
}