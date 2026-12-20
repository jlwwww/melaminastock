package com.proyectomobiliario.melaminastock.interfaces;

import com.proyectomobiliario.melaminastock.model.EstadoOrden;
import com.proyectomobiliario.melaminastock.model.OrdenTrabajo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IOrdenTrabajo extends JpaRepository<OrdenTrabajo, Integer> {
    Optional<OrdenTrabajo> findByCodigo(String codigo);

    List<OrdenTrabajo> findAllByOrderByCodigoAsc();

    List<OrdenTrabajo> findByEstadoOrderByCodigoAsc(EstadoOrden estado);
}

