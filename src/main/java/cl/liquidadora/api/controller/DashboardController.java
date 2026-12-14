package cl.liquidadora.api.controller;

import cl.liquidadora.api.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dashboard")
@CrossOrigin(origins = "*")
@Tag(name = "Dashboard", description = "Metricas y resumen general del panel de administracion")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    @Operation(summary = "Obtener metricas principales")
    public ResponseEntity<Object> obtenerMetricas() {
        return ResponseEntity.ok(dashboardService.obtenerMetricas());
    }

    @GetMapping("/ventas-categoria")
    @Operation(summary = "Ingresos y unidades vendidas por categoría (órdenes pagadas, enviadas y entregadas)")
    public ResponseEntity<List<Map<String, Object>>> ventasPorCategoria() {
        return ResponseEntity.ok(dashboardService.ventasPorCategoria());
    }
}