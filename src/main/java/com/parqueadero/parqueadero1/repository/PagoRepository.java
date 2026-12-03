package com.parqueadero.parqueadero1.repository;

import com.parqueadero.parqueadero1.model.Enums.EstadoPago;
import com.parqueadero.parqueadero1.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    @Query("select coalesce(sum(p.monto), 0) from Pago p " +
            "where p.fecha between :desde and :hasta " +
            "and p.estado = :estado")
    BigDecimal sumarIngresos(@Param("desde") LocalDate desde,
                             @Param("hasta") LocalDate hasta,
                             @Param("estado") EstadoPago estado);
}