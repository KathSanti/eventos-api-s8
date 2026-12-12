package com.duoc.mscompras.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.duoc.mscompras.dto.EstadisticaEventoDto;
import com.duoc.mscompras.model.Compra;

public interface CompraRepository extends JpaRepository<Compra, Long> {

    // Compras activas de UNA persona:
    List<Compra> findByUsuarioIdAndActivaTrue(String usuarioId);


    @Query("""
    SELECT new com.duoc.mscompras.dto.EstadisticaEventoDto(
        c.nombreEvento, COUNT(c), COALESCE(SUM(c.cantidad), 0L))
    FROM Compra c
    GROUP BY c.nombreEvento
    ORDER BY COUNT(c) DESC
    """)
    List<EstadisticaEventoDto> estadisticasPorEvento();
}
