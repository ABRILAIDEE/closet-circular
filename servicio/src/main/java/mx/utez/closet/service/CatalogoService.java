package mx.utez.closet.service;

import mx.utez.closet.dto.CategoriaDto;
import mx.utez.closet.dto.CategoriaRequest;
import mx.utez.closet.dto.PuntoDto;
import mx.utez.closet.dto.PuntoRequest;
import mx.utez.closet.model.Categoria;
import mx.utez.closet.model.PuntoEntrega;
import mx.utez.closet.repository.CategoriaRepository;
import mx.utez.closet.repository.PedidoRepository;
import mx.utez.closet.repository.PrendaRepository;
import mx.utez.closet.repository.PuntoEntregaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

/** Catalogos del SuperAdmin: categorias y puntos de entrega. */
@Service
@Transactional
public class CatalogoService {

    private final CategoriaRepository categorias;
    private final PuntoEntregaRepository puntos;
    private final PrendaRepository prendas;
    private final PedidoRepository pedidos;

    public CatalogoService(CategoriaRepository categorias, PuntoEntregaRepository puntos,
                           PrendaRepository prendas, PedidoRepository pedidos) {
        this.categorias = categorias;
        this.puntos = puntos;
        this.prendas = prendas;
        this.pedidos = pedidos;
    }

    @Transactional(readOnly = true)
    public List<CategoriaDto> categorias() {
        return categorias.findAllByOrderByNombreAsc().stream().map(CategoriaDto::de).toList();
    }

    public CategoriaDto crearCategoria(CategoriaRequest req) {
        validarNombreCategoria(req.nombre().trim(), null);
        return CategoriaDto.de(categorias.save(new Categoria(req.nombre().trim())));
    }

    public CategoriaDto editarCategoria(Long id, CategoriaRequest req) {
        Categoria c = buscarCategoria(id);
        validarNombreCategoria(req.nombre().trim(), id);
        c.setNombre(req.nombre().trim());
        return CategoriaDto.de(c);
    }

    public void eliminarCategoria(Long id) {
        Categoria c = buscarCategoria(id);
        if (prendas.existsByCategoriaId(id)) {
            throw new IllegalArgumentException("Hay prendas en esta categoría. Cámbialas de categoría antes de eliminarla");
        }
        categorias.delete(c);
    }

    @Transactional(readOnly = true)
    public List<PuntoDto> puntos() {
        return puntos.findAllByOrderByNombreAsc().stream().map(PuntoDto::de).toList();
    }

    public PuntoDto crearPunto(PuntoRequest req) {
        validarNombrePunto(req.nombre().trim(), null);
        return PuntoDto.de(puntos.save(new PuntoEntrega(req.nombre().trim(), req.direccion().trim())));
    }

    public PuntoDto editarPunto(Long id, PuntoRequest req) {
        PuntoEntrega p = buscarPunto(id);
        validarNombrePunto(req.nombre().trim(), id);
        p.setNombre(req.nombre().trim());
        p.setDireccion(req.direccion().trim());
        return PuntoDto.de(p);
    }

    public void eliminarPunto(Long id) {
        PuntoEntrega p = buscarPunto(id);
        if (pedidos.existsByPuntoId(id)) {
            throw new IllegalArgumentException("Hay apartados con este punto de entrega, no se puede eliminar");
        }
        puntos.delete(p);
    }

    private Categoria buscarCategoria(Long id) {
        return categorias.findById(id).orElseThrow(() -> new NoSuchElementException("La categoría no existe"));
    }

    private PuntoEntrega buscarPunto(Long id) {
        return puntos.findById(id).orElseThrow(() -> new NoSuchElementException("El punto de entrega no existe"));
    }

    private void validarNombreCategoria(String nombre, Long id) {
        if (categorias.findByNombre(nombre).filter(c -> !c.getId().equals(id)).isPresent()) {
            throw new IllegalArgumentException("Ya existe esa categoría");
        }
    }

    private void validarNombrePunto(String nombre, Long id) {
        if (puntos.findByNombre(nombre).filter(p -> !p.getId().equals(id)).isPresent()) {
            throw new IllegalArgumentException("Ya existe un punto de entrega con ese nombre");
        }
    }
}
