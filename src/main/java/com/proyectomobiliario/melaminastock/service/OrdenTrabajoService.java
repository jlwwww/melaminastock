package com.proyectomobiliario.melaminastock.service;

import com.proyectomobiliario.melaminastock.interfaces.IOrdenTrabajo;
import com.proyectomobiliario.melaminastock.model.OrdenTrabajo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrdenTrabajoService {

    private final IOrdenTrabajo ordenTrabajoRepository;

    public OrdenTrabajoService(IOrdenTrabajo ordenTrabajoRepository) {
        this.ordenTrabajoRepository = ordenTrabajoRepository;
    }

    @Transactional(readOnly = true)
    public List<OrdenTrabajo> listar() {
        return ordenTrabajoRepository.findAllByOrderByCodigoAsc();
    }

    @Transactional(readOnly = true)
    public Optional<OrdenTrabajo> buscar(Integer id) {
        if (id == null) return Optional.empty();
        return ordenTrabajoRepository.findById(id);
    }

    /** Al editar, el código puede seguir siendo el de la propia orden. */
    @Transactional(readOnly = true)
    public boolean codigoDisponible(String codigo, Integer id) {
        if (codigo == null) return true;
        return ordenTrabajoRepository.findByCodigo(codigo.trim())
                .map(existente -> existente.getId().equals(id))
                .orElse(true);
    }

    public OrdenTrabajo guardar(OrdenTrabajo formulario) {
        OrdenTrabajo orden = formulario.getId() == null
                ? new OrdenTrabajo()
                : ordenTrabajoRepository.findById(formulario.getId()).orElse(null);
        if (orden == null) return null;

        orden.setCodigo(limpiar(formulario.getCodigo()));
        orden.setCliente(limpiar(formulario.getCliente()));
        orden.setDescripcion(limpiar(formulario.getDescripcion()));
        orden.setFechaInicio(formulario.getFechaInicio());
        orden.setEstado(formulario.getEstado());
        return ordenTrabajoRepository.save(orden);
    }

    public boolean cerrar(Integer id) {
        Optional<OrdenTrabajo> orden = buscar(id);
        if (orden.isEmpty()) return false;
        orden.get().cerrar();
        ordenTrabajoRepository.save(orden.get());
        return true;
    }

    private String limpiar(String texto) {
        if (texto == null) return null;
        String limpio = texto.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
