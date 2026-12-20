package com.proyectomobiliario.melaminastock.interfaces;

import com.proyectomobiliario.melaminastock.model.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IMaterial extends JpaRepository<Material, Integer> {

    List<Material> findByActivoTrue();
    List<Material> findAllByOrderByNombreAsc();
    @Query(value = "SELECT * FROM material WHERE id = :id AND activo = TRUE FOR UPDATE", nativeQuery = true)
    Optional<Material> bloquearActivo(int id);

    @Query("select count(v) from Movimiento v where v.material.id = :id")
    long contarMovimientos(int id);

    @Query("select count(r) from Retazo r where r.material.id = :id")
    long contarRetazos(int id);

    List<Material> findByActivoTrueAndNombreContainingIgnoreCase(String nombre);

    @Query("""
        select m from Material m
        where m.activo = true
          and (lower(m.nombre) like lower(concat('%', :texto, '%'))
               or lower(m.codigo) like lower(concat('%', :texto, '%')))
        order by m.nombre
        """)
    List<Material> buscarActivosPorNombreOCodigo(String texto);

    // Consulta derivada para buscar por código
    Optional<Material> findByCodigo(String codigo);

    // Materiales cuyo stock actual está en o por debajo de su propio mínimo
    @Query("select m from Material m where m.activo = true and m.stockActual <= m.stockMinimo order by m.stockActual asc")
    List<Material> findBajoMinimo();
}
