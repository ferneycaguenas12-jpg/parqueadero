package com.parqueadero.parqueadero1.repository;

import com.parqueadero.parqueadero1.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}