package cl.liquidadora.api.controller;

import cl.liquidadora.api.model.Comuna;
import cl.liquidadora.api.model.Region;
import cl.liquidadora.api.service.UbicacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Ubicacion", description = "Listado de regiones y comunas de Chile")
public class UbicacionController {

    private final UbicacionService ubicacionService;

    public UbicacionController(UbicacionService ubicacionService) {
        this.ubicacionService = ubicacionService;
    }

    @GetMapping("/regiones")
    @Operation(summary = "Listar todas las regiones")
    public List<Region> listarRegiones() {
        return ubicacionService.obtenerRegiones();
    }

    @GetMapping("/comunas")
    @Operation(summary = "Listar comunas de una región (?id_region=7)")
    public List<Comuna> listarComunas(@RequestParam(name = "id_region") Integer idRegion) {
        return ubicacionService.obtenerComunasPorRegion(idRegion);
    }
}