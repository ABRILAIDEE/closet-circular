package mx.utez.closet.repository;

import mx.utez.closet.model.PuntoEntrega;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PuntoEntregaRepository extends JpaRepository<PuntoEntrega, Long> {

    List<PuntoEntrega> findAllByOrderByNombreAsc();

    Optional<PuntoEntrega> findByNombre(String nombre);
}
