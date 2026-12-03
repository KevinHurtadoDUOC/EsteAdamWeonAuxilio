package cl.duoc.SonidoVivo_BackEnd.repository;

import cl.duoc.SonidoVivo_BackEnd.model.EstadoPedido;
import cl.duoc.SonidoVivo_BackEnd.model.Pedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @EntityGraph(attributePaths = {"usuario", "detalles"})
    List<Pedido> findByUsuarioIdOrderByFechaDesc(Long usuarioId);

    @EntityGraph(attributePaths = {"usuario", "detalles"})
    List<Pedido> findAllByOrderByFechaDesc();

    @EntityGraph(attributePaths = {"usuario", "detalles"})
    Optional<Pedido> findWithDetallesById(Long id);

    @EntityGraph(attributePaths = {"detalles"})
    List<Pedido> findByFechaGreaterThanEqualAndEstadoNotOrderByFechaDesc(
            LocalDateTime desde,
            EstadoPedido estadoExcluido
    );

    boolean existsByUsuarioId(Long usuarioId);
}
