package com.parqueadero.parqueadero1.repository;

import com.parqueadero.parqueadero1.model.Moto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MotoRepository extends JpaRepository<Moto, Long> {

    Optional<Moto> findByPlaca(String placa);
}