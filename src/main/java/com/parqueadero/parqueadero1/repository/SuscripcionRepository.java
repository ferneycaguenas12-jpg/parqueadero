package com.parqueadero.parqueadero1.repository;

import com.parqueadero.parqueadero1.model.Enums.EstadoMoto;
import com.parqueadero.parqueadero1.model.Suscripcion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface SuscripcionRepository extends JpaRepository<Suscripcion, Long> {

    @Query("select s from Suscripcion s join fetch s.moto m join fetch m.cliente c " +
            "where m.estado = :estado and s.fechaVencimiento < :hoy")
    List<Suscripcion> morosos(@Param("estado") EstadoMoto estado, @Param("hoy") LocalDate hoy);

    @Query("select s from Suscripcion s join fetch s.moto m join fetch m.cliente c " +
            "where m.estado = :estado and s.fechaVencimiento between :desde and :hasta")
    List<Suscripcion> porVencer(@Param("estado") EstadoMoto estado,
                                @Param("desde") LocalDate desde,
                                @Param("hasta") LocalDate hasta);

    @Query("select count(s) from Suscripcion s where s.moto.estado = :estado")
    long contarPorEstadoMoto(@Param("estado") EstadoMoto estado);

    @Query("select s from Suscripcion s join fetch s.moto m join fetch m.cliente c " +
            "where upper(m.placa) like upper(concat('%', :q, '%')) " +
            "or upper(c.nombre) like upper(concat('%', :q, '%')) " +
            "or c.telefono like concat('%', :q, '%') " +
            "order by m.estado, s.fechaVencimiento")
    List<Suscripcion> buscar(@Param("q") String q);

    List<Suscripcion> findByMotoId(Long motoId);
}