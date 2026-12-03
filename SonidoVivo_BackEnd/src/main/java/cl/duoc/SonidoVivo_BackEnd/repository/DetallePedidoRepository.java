package cl.duoc.SonidoVivo_BackEnd.repository;

import cl.duoc.SonidoVivo_BackEnd.model.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {

    boolean existsByProductoId(String productoId);
}
