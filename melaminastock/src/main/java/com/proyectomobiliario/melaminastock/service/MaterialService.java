package com.proyectomobiliario.melaminastock.service;

import com.proyectomobiliario.melaminastock.interfaceService.IMaterialService;
import com.proyectomobiliario.melaminastock.interfaces.IMaterial;
import com.proyectomobiliario.melaminastock.interfaces.IOrdenTrabajo;
import com.proyectomobiliario.melaminastock.model.EstadoOrden;
import com.proyectomobiliario.melaminastock.model.Material;
import com.proyectomobiliario.melaminastock.model.OrdenTrabajo;
import com.proyectomobiliario.melaminastock.model.TipoMaterial;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MaterialService implements IMaterialService {

    private final IMaterial materialRepository;
    private final IOrdenTrabajo ordenTrabajoRepository;

    public MaterialService(IMaterial materialRepository, IOrdenTrabajo ordenTrabajoRepository) {
        this.materialRepository = materialRepository;
        this.ordenTrabajoRepository = ordenTrabajoRepository;
    }

    /** Carga los catálogos de muestra si las tablas correspondientes están vacías. */
    @PostConstruct
    public void inicializarDatosSiEsNecesario() {
        if (materialRepository.count() == 0) {
            materialRepository.save(new Material(null, "TAB-BLA-18", "Tablero Melamina Blanco 18mm (2.14 x 2.44 m)", TipoMaterial.MATERIA_PRIMA, "plancha", 15, 5));
            materialRepository.save(new Material(null, "TAB-ROB-18", "Tablero Melamina Roble Santana 18mm (2.15 x 2.44 m)", TipoMaterial.MATERIA_PRIMA, "plancha", 3, 5));
            materialRepository.save(new Material(null, "TAP-BLA-22", "Tapacanto Delgado Blanco 22mm x 0.45mm", TipoMaterial.MATERIA_PRIMA, "metro", 180, 50));
            materialRepository.save(new Material(null, "HER-BIS-35", "Bisagra Cangrejo Cierre Lento 35mm", TipoMaterial.MATERIA_PRIMA, "par", 45, 20));
            materialRepository.save(new Material(null, "HER-COR-45", "Corredera Telescópica Pesada 45cm Zincada", TipoMaterial.MATERIA_PRIMA, "par", 6, 10));
            materialRepository.save(new Material(null, "FIJ-TOR-50", "Tornillo Spax Autorroscante 4x50mm (x500)", TipoMaterial.MATERIA_PRIMA, "caja", 12, 5));
            materialRepository.save(new Material(null, "MUE-CLO-01", "Clóset 3 Puertas y 2 Cajones Roble", TipoMaterial.PRODUCTO_TERMINADO, "unidad", 2, 1));
            materialRepository.save(new Material(null, "MUE-ESC-01", "Escritorio Juvenil con Cajonera Blanco", TipoMaterial.PRODUCTO_TERMINADO, "unidad", 1, 2));
        }

        if (ordenTrabajoRepository.count() == 0) {
            // Las órdenes de demostración nacen EN_PROCESO para que se puedan registrar salidas y retazos
            ordenTrabajoRepository.save(ordenDemo("OT-2026-001", "Inmobiliaria Los Sauces SAC"));
            ordenTrabajoRepository.save(ordenDemo("OT-2026-002", "Juan Carlos Pérez"));
            ordenTrabajoRepository.save(ordenDemo("OT-2026-003", "Condominio Vista Verde"));
        }
    }

    private OrdenTrabajo ordenDemo(String codigo, String cliente) {
        OrdenTrabajo orden = new OrdenTrabajo(null, codigo, cliente, EstadoOrden.EN_PROCESO);
        orden.setFechaInicio(LocalDate.now());
        return orden;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Material> listar() {
        return materialRepository.findByActivoTrue();
    }

    /** Alias usado por los controladores de movimientos y mermas. */
    public List<Material> listarTodos() {
        return listar();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Material> listar(String q) {
        if (q == null || q.trim().isEmpty()) {
            return materialRepository.findByActivoTrue();
        }
        return materialRepository.buscarActivosPorNombreOCodigo(q.trim());
    }

    /** También encuentra materiales retirados para las consultas de historial. */
    @Override
    @Transactional(readOnly = true)
    public Optional<Material> listarId(int id) {
        return materialRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Material> buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            return Optional.empty();
        }
        return materialRepository.findByCodigo(codigo.trim());
    }

    /** Bloquea la fila del material activo hasta que termina la transacción. */
    @Transactional
    public Material buscar(Integer id) {
        if (id == null) return null;
        return materialRepository.bloquearActivo(id).orElse(null);
    }

    @Override
    public Material guardar(Material material) {
        normalizar(material);
        return materialRepository.save(material);
    }

    /** Conserva el stock actual al editar el material. */
    @Override
    public Material actualizarDatos(Material formulario) {
        if (formulario == null || formulario.getId() == null) {
            return null;
        }

        Material actual = materialRepository.bloquearActivo(formulario.getId()).orElse(null);
        if (actual == null) {
            return null;
        }

        actual.setCodigo(limpiar(formulario.getCodigo()));
        actual.setNombre(limpiar(formulario.getNombre()));
        actual.setTipo(formulario.getTipo());
        actual.setUnidadMedida(limpiar(formulario.getUnidadMedida()));
        actual.setStockMinimo(formulario.getStockMinimo());

        return materialRepository.save(actual);
    }

    /** Aplica baja lógica si hay movimientos o retazos asociados. */
    @Override
    public void eliminar(int id) {
        var material = materialRepository.bloquearActivo(id);
        if (material.isEmpty()) return;
        if (materialRepository.contarMovimientos(id) > 0 || materialRepository.contarRetazos(id) > 0) {
            material.get().retirar();
        } else {
            materialRepository.delete(material.get());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Material> listarBajoStockMinimo() {
        return materialRepository.findBajoMinimo();
    }

    public List<Material> listarBajoMinimo() {
        return listarBajoStockMinimo();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrdenTrabajo> listarOrdenesTrabajo() {
        return ordenTrabajoRepository.findAll();
    }

    public List<OrdenTrabajo> listarOrdenes() {
        return listarOrdenesTrabajo();
    }

    @Transactional(readOnly = true)
    public List<OrdenTrabajo> listarOrdenesEnProceso() {
        return ordenTrabajoRepository.findByEstadoOrderByCodigoAsc(EstadoOrden.EN_PROCESO);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrdenTrabajo> buscarOrdenTrabajoPorId(int id) {
        return ordenTrabajoRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<OrdenTrabajo> buscarOrdenPorCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            return Optional.empty();
        }
        return ordenTrabajoRepository.findByCodigo(codigo.trim());
    }

    public OrdenTrabajo buscarOrdenPorId(Integer id) {
        if (id == null) return null;
        return ordenTrabajoRepository.findById(id).orElse(null);
    }

    private void normalizar(Material material) {
        if (material == null) return;
        material.setCodigo(limpiar(material.getCodigo()));
        material.setNombre(limpiar(material.getNombre()));
        material.setUnidadMedida(limpiar(material.getUnidadMedida()));
    }

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }
}
