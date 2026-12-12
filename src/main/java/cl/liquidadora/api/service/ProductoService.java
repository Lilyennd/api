package cl.liquidadora.api.service;

import cl.liquidadora.api.dto.ProductoRequest;
import cl.liquidadora.api.exception.RecursoNoEncontradoException;
import cl.liquidadora.api.exception.ReglaNegocioException;
import cl.liquidadora.api.model.Categoria;
import cl.liquidadora.api.model.Producto;
import cl.liquidadora.api.repository.CategoriaRepository;
import cl.liquidadora.api.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public List<Producto> listar(Integer idCategoria, String buscar) {
        String texto = (buscar == null || buscar.isBlank()) ? null : buscar.trim();
        return productoRepository.filtrar(idCategoria, texto);
    }

    public Producto obtener(Integer id) {
        return productoRepository.findByIdProductoAndActivoTrue(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
    }

    public List<Producto> ofertas() {
        return productoRepository.findByActivoTrueAndEnOfertaTrue();
    }

    public List<Producto> criticos() {
        return productoRepository.findCriticos();
    }

    @Transactional
    public Producto crear(ProductoRequest req) {
        if (productoRepository.existsByCodigoProducto(req.getCodigoProducto())) {
            throw new ReglaNegocioException("Ya existe un producto con ese código");
        }
        Producto producto = new Producto();
        copiarDatos(producto, req);
        return productoRepository.save(producto);
    }

    @Transactional
    public Producto actualizar(Integer id, ProductoRequest req) {
        Producto producto = obtener(id);
        if (productoRepository.existsByCodigoProductoAndIdProductoNot(req.getCodigoProducto(), id)) {
            throw new ReglaNegocioException("Ya existe otro producto con ese código");
        }
        copiarDatos(producto, req);
        return productoRepository.save(producto);
    }

    @Transactional
    public void eliminar(Integer id) {
        Producto producto = obtener(id);
        producto.setActivo(false);
        productoRepository.save(producto);
    }

    private void copiarDatos(Producto producto, ProductoRequest req) {
        if (req.getPrecioOriginal() != null && req.getPrecioOriginal().compareTo(req.getPrecio()) < 0) {
            throw new ReglaNegocioException("El precio original no puede ser menor al precio de liquidación");
        }

        Categoria categoria = categoriaRepository.findById(req.getIdCategoria())
                .orElseThrow(() -> new RecursoNoEncontradoException("La categoría no existe"));

        producto.setCodigoProducto(req.getCodigoProducto().trim());
        producto.setNombre(req.getNombre().trim());
        producto.setDescripcion(req.getDescripcion());
        producto.setPrecio(req.getPrecio());
        producto.setPrecioOriginal(req.getPrecioOriginal());
        producto.setEnOferta(Boolean.TRUE.equals(req.getEnOferta()));
        producto.setStock(req.getStock());
        producto.setStockCritico(req.getStockCritico() != null ? req.getStockCritico() : 0);
        producto.setFechaVencimiento(req.getFechaVencimiento());
        producto.setImagenPrincipal(req.getImagenPrincipal());
        producto.setCategoria(categoria);
    }
}