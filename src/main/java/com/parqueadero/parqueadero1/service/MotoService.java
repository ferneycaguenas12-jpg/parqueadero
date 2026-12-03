package com.parqueadero.parqueadero1.service;

import com.parqueadero.parqueadero1.model.Enums;
import com.parqueadero.parqueadero1.model.Moto;
import com.parqueadero.parqueadero1.repository.MotoRepository;
import com.parqueadero.parqueadero1.repository.SuscripcionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class MotoService {

    private final MotoRepository motoRepository;
    private final SuscripcionRepository suscripcionRepository;

    @Transactional
    public void pausar(Long motoId) {
        Moto m = buscar(motoId);
        m.setEstado(Enums.EstadoMoto.RETIRADA);
        m.setFechaRetiro(LocalDate.now());
    }

    @Transactional
    public void reactivar(Long motoId) {
        Moto m = buscar(motoId);
        LocalDate hoy = LocalDate.now();
        m.setEstado(Enums.EstadoMoto.ACTIVA);
        m.setFechaRetiro(null);
        // Nuevo ciclo de cobro: la fecha de ingreso vuelve a ser hoy y el primer pago extiende desde hoy
        suscripcionRepository.findByMotoId(motoId).forEach(s -> {
            s.setFechaIngreso(hoy);
            s.setFechaVencimiento(hoy);
        });
    }

    private Moto buscar(Long motoId) {
        return motoRepository.findById(motoId)
                .orElseThrow(() -> new IllegalArgumentException("Moto no encontrada"));
    }
}