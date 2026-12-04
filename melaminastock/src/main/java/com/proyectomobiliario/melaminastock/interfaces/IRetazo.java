package com.proyectomobiliario.melaminastock.interfaces;

import com.proyectomobiliario.melaminastock.model.Retazo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IRetazo extends JpaRepository<Retazo, Integer> {

    /** Carga el tablero y la orden en la misma consulta. */
    @Override
    @EntityGraph(attributePaths = {"material", "ordenTrabajo"})
    List<Retazo> findAll();

    int countByReutilizableTrue();
}
