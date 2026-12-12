package cl.liquidadora.api.repository;

import cl.liquidadora.api.model.Blog;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;


public interface BlogRepository extends JpaRepository<Blog, Integer> {
    List<Blog> findByActivoTrue();
}
