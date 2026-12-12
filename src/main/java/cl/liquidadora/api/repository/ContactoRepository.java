package cl.liquidadora.api.repository;

import cl.liquidadora.api.model.Contacto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactoRepository extends JpaRepository<Contacto, Integer> {
    long countByLeidoFalse();
}
