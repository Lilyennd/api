package cl.liquidadora.api.repository;

import cl.liquidadora.api.model.Orden;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrdenRepository extends JpaRepository<Orden, Integer> {
    List<Orden> findByUsuarioIdUsuarioOrderByFechaOrdenDesc(Integer idUsuario);

    @Query("SELECT o FROM Orden o WHERE o.fechaOrden >= :desde AND o.fechaOrden < :hasta ORDER BY o.fechaOrden DESC")
    List<Orden> buscarPorRangoFechas(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    @Query("SELECT SUM(o.total) FROM Orden o WHERE o.estado = :estado")
    BigDecimal sumarTotalPorEstado(@Param("estado") String estado);

    @Query("SELECT COALESCE(SUM(o.total), 0) FROM Orden o WHERE o.estado IN :estados")
    BigDecimal sumarTotalPorEstados(@Param("estados") Collection<String> estados);

    long countByEstadoIn(Collection<String> estados);
    
    Optional<Orden> findByNumeroOrden(String numeroOrden);

    // Ventas agrupadas por categoría: [nombre_categoria, ingresos, unidades]
    @Query("SELECT d.producto.categoria.nombreCategoria, SUM(d.subtotal), SUM(d.cantidad) "
         + "FROM OrdenDetalle d "
         + "WHERE d.orden.estado IN :estados "
         + "GROUP BY d.producto.categoria.nombreCategoria "
         + "ORDER BY SUM(d.subtotal) DESC")
    List<Object[]> ventasPorCategoria(@Param("estados") Collection<String> estados);
}