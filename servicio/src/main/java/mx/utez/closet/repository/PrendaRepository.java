package mx.utez.closet.repository;

import mx.utez.closet.model.Prenda;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PrendaRepository extends JpaRepository<Prenda, Long> {

    /** Catalogo publico: solo disponibles y de vendedores activos. */
    @Query("""
            select p from Prenda p join fetch p.categoria join fetch p.vendedor v
            where p.disponibilidad = DISPONIBLE and v.activo = true
              and (:texto = '' or lower(p.titulo) like concat('%', :texto, '%')
                   or lower(p.descripcion) like concat('%', :texto, '%'))
              and (:categoriaId is null or p.categoria.id = :categoriaId)
              and (:talla = '' or p.talla = :talla)
            order by p.creadaEn desc, p.id desc""")
    List<Prenda> catalogo(String texto, Long categoriaId, String talla, Limit limite);

    @EntityGraph(attributePaths = {"categoria", "vendedor"})
    List<Prenda> findByVendedorIdOrderByIdDesc(Long vendedorId);

    @EntityGraph(attributePaths = {"categoria", "vendedor"})
    List<Prenda> findAllByOrderByIdDesc();

    boolean existsByCategoriaId(Long categoriaId);

    boolean existsByVendedorId(Long vendedorId);

    /**
     * Aparta en un solo UPDATE: si dos personas dan clic al mismo tiempo,
     * MySQL solo deja pasar a una (devuelve 1) y la otra recibe 0.
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Prenda p set p.disponibilidad = APARTADA where p.id = :id and p.disponibilidad = DISPONIBLE")
    int apartar(Long id);
}
