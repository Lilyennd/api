package cl.liquidadora.api.repository;

import cl.liquidadora.api.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    Optional<Producto> findByIdProductoAndActivoTrue(Integer idProducto);

    boolean existsByCodigoProducto(String codigoProducto);

    boolean existsByCodigoProductoAndIdProductoNot(String codigoProducto, Integer idProducto);

    List<Producto> findByActivoTrueAndEnOfertaTrue();

    long countByActivoTrue();

    long countByCategoriaIdCategoriaAndActivoTrue(Integer idCategoria);

    @Query("SELECT p FROM Producto p WHERE p.activo = true AND p.stock <= p.stockCritico")
    List<Producto> findCriticos();

    @Query("SELECT COUNT(p) FROM Producto p WHERE p.activo = true AND p.stock <= p.stockCritico")
    long contarCriticos();

    @Query("SELECT COALESCE(SUM(p.stock), 0) FROM Producto p WHERE p.activo = true")
    Long sumarStockActivo();

    @Query("SELECT p FROM Producto p WHERE p.activo = true "
         + "AND (:idCategoria IS NULL OR p.categoria.idCategoria = :idCategoria) "
         + "AND (:buscar IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :buscar, '%'))) "
         + "ORDER BY p.idProducto")
    List<Producto> filtrar(@Param("idCategoria") Integer idCategoria,
                           @Param("buscar") String buscar);
}