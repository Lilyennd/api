package cl.liquidadora.api.repository;

import cl.liquidadora.api.model.Comuna;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;

public interface ComunaRepository extends JpaRepository<Comuna, Integer> {
    List<Comuna> findByRegionIdRegion(Integer idRegion);
}
