package cl.liquidadora.api.repository;

import cl.liquidadora.api.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

    List<Categoria> findByActivoTrue();

    Optional<Categoria> findByNombreCategoriaIgnoreCase(String nombreCategoria);
}