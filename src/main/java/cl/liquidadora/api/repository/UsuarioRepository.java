package cl.liquidadora.api.repository;

import cl.liquidadora.api.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByCorreoAndActivoTrue(String correo);
    List<Usuario> findByActivoTrue();
    long countByActivoTrue();
    long countByActivoTrueAndFechaRegistroAfter(LocalDateTime desde);
}
