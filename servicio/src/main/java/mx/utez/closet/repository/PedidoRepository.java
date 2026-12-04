package mx.utez.closet.repository;

import jakarta.persistence.LockModeType;
import mx.utez.closet.model.EstadoPedido;
import mx.utez.closet.model.Pedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @EntityGraph(attributePaths = {"prenda.vendedor", "cliente", "punto"})
    List<Pedido> findByClienteIdOrderByIdDesc(Long clienteId);

    @EntityGraph(attributePaths = {"prenda.vendedor", "cliente", "punto"})
    List<Pedido> findByPrendaVendedorIdOrderByIdDesc(Long vendedorId);

    List<Pedido> findByPrendaId(Long prendaId);

    boolean existsByPrendaIdAndEstadoNot(Long prendaId, EstadoPedido estado);

    boolean existsByPuntoId(Long puntoId);

    boolean existsByClienteId(Long clienteId);

    /** Bloquea la fila: evita que el cliente cancele justo cuando el vendedor marca la entrega. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pedido p where p.id = :id")
    Optional<Pedido> buscarParaCambiar(Long id);
}
