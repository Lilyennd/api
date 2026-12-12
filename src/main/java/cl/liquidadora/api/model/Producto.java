package cl.liquidadora.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "productos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Integer idProducto;

    @Column(name = "codigo_producto", nullable = false, unique = true, length = 50)
    private String codigoProducto;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(name = "precio_original", precision = 10, scale = 2)
    private BigDecimal precioOriginal;

    @Builder.Default
    @Column(name = "en_oferta", nullable = false)
    private Boolean enOferta = false;

    @Builder.Default
    @Column(nullable = false)
    private Integer stock = 0;

    @Builder.Default
    @Column(name = "stock_critico")
    private Integer stockCritico = 0;

    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;

    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    @Column(name = "imagen_principal", length = 255)
    private String imagenPrincipal;

    @Builder.Default
    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "fecha_creacion", insertable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion", insertable = false, updatable = false)
    private LocalDateTime fechaActualizacion;

    @JsonProperty(value = "id_categoria", access = JsonProperty.Access.READ_ONLY)
    public Integer getIdCategoria() {
        return categoria != null ? categoria.getIdCategoria() : null;
    }

    @JsonProperty(value = "nombre_categoria", access = JsonProperty.Access.READ_ONLY)
    public String getNombreCategoria() {
        return categoria != null ? categoria.getNombreCategoria() : null;
    }

    @JsonProperty(value = "porcentaje_descuento", access = JsonProperty.Access.READ_ONLY)
    public Integer getPorcentajeDescuento() {
        if (precio == null || precioOriginal == null || precioOriginal.signum() <= 0) {
            return 0;
        }
        int porcentaje = precioOriginal.subtract(precio)
                .multiply(BigDecimal.valueOf(100))
                .divide(precioOriginal, 0, RoundingMode.HALF_UP)
                .intValue();
        return Math.max(porcentaje, 0);
    }
}