package cl.liquidadora.api.controller;

import cl.liquidadora.api.dto.ProductoRequest;
import cl.liquidadora.api.model.Producto;
import cl.liquidadora.api.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/productos")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "CRUD de productos en liquidación")
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping
    @Operation(summary = "Listar productos (filtros opcionales: id_categoria y buscar)")
    public List<Producto> listar(
            @RequestParam(name = "id_categoria", required = false) Integer idCategoria,
            @RequestParam(name = "buscar", required = false) String buscar) {
        return productoService.listar(idCategoria, buscar);
    }

    @GetMapping("/ofertas")
    @Operation(summary = "Listar productos en oferta")
    public List<Producto> ofertas() {
        return productoService.ofertas();
    }

    @GetMapping("/criticos")
    @Operation(summary = "Listar productos con stock crítico (solo ADMIN)")
    public List<Producto> criticos() {
        return productoService.criticos();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener el detalle de un producto")
    public Producto obtener(@PathVariable Integer id) {
        return productoService.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Crear producto (solo ADMIN)")
    public ResponseEntity<Producto> crear(@Valid @RequestBody ProductoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(req));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto (solo ADMIN)")
    public Producto actualizar(@PathVariable Integer id, @Valid @RequestBody ProductoRequest req) {
        return productoService.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto (solo ADMIN)")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}