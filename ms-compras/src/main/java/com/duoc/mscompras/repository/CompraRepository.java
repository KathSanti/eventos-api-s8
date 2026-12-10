package com.duoc.mscompras.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.duoc.mscompras.model.Compra;

public interface CompraRepository extends JpaRepository<Compra, Long> {

    // Compras activas de UNA persona:
    List<Compra> findByUsuarioIdAndActivaTrue(String usuarioId);
}
