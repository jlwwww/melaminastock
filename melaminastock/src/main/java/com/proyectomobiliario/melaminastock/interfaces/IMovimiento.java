package com.proyectomobiliario.melaminastock.interfaces;

import com.proyectomobiliario.melaminastock.model.Movimiento;
import com.proyectomobiliario.melaminastock.model.TipoMovimiento;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IMovimiento extends JpaRepository<Movimiento, Integer> {

    /** Los filtros nulos se omiten. Carga el material y la orden en la misma consulta. */
    @Query("""
        select m from Movimiento m join fetch m.material left join fetch m.ordenTrabajo
        where (:desde is null or m.fecha >= :desde) and (:fin is null or m.fecha < :fin)
          and (:materialId is null or m.material.id = :materialId)
          and (:tipo is null or m.tipo = :tipo)
        order by m.fecha desc, m.id desc
        """)
    List<Movimiento> filtrar(LocalDateTime desde, LocalDateTime fin, Integer materialId, TipoMovimiento tipo);

    @EntityGraph(attributePaths = {"material", "ordenTrabajo"})
    List<Movimiento> findAllByOrderByFechaDesc();
}
