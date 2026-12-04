package cl.aromedelite.api.repository;

import cl.aromedelite.api.model.Producto;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    Optional<Producto> findBySlug(String slug);

    boolean existsBySlug(String slug);
}
