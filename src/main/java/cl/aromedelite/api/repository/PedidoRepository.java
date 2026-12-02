package cl.aromedelite.api.repository;

import cl.aromedelite.api.model.Pedido;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUsuarioCorreoOrderByFechaDesc(String correo);

    List<Pedido> findAllByOrderByFechaDesc();

    boolean existsByUsuarioId(Long usuarioId);
}
