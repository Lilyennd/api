package cl.liquidadora.api.service;

import cl.liquidadora.api.model.Comuna;
import cl.liquidadora.api.model.Region;
import cl.liquidadora.api.repository.ComunaRepository;
import cl.liquidadora.api.repository.RegionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UbicacionService {
    private final RegionRepository regionRepository;
    private final ComunaRepository comunaRepository;

    public UbicacionService(RegionRepository regionRepository, ComunaRepository comunaRepository) {
        this.regionRepository = regionRepository;
        this.comunaRepository = comunaRepository;
    }

    public List<Region> obtenerRegiones() {
        return regionRepository.findAll();
    }

    public List<Comuna> obtenerComunasPorRegion(Integer idRegion) {
        return comunaRepository.findByRegionIdRegion(idRegion);
    }
}
