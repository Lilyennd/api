package cl.liquidadora.api.repository;

import cl.liquidadora.api.model.Cupon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CuponRepository extends JpaRepository<Cupon, Integer> {
    Optional<Cupon> findByCodigoAndActivoTrue(String codigo);
}
