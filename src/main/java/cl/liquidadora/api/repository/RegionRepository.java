package cl.liquidadora.api.repository;

import cl.liquidadora.api.model.Region;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegionRepository extends JpaRepository<Region, Integer> {
}
