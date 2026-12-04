package mx.utez.closet.service;

import mx.utez.closet.dto.PrendaDto;
import mx.utez.closet.dto.PrendaRequest;
import mx.utez.closet.model.Disponibilidad;
import mx.utez.closet.model.EstadoPedido;
import mx.utez.closet.model.Foto;
import mx.utez.closet.model.Prenda;
import mx.utez.closet.repository.*;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

@Service
@Transactional
public class PrendaService {

    private static final int MAXIMO_CATALOGO = 200;
    private static final int MAXIMO_FOTO_BYTES = 2 * 1024 * 1024;

    private final PrendaRepository prendas;
    private final FotoRepository fotos;
    private final CategoriaRepository categorias;
    private final UsuarioRepository usuarios;
    private final PedidoRepository pedidos;

    public PrendaService(PrendaRepository prendas, FotoRepository fotos, CategoriaRepository categorias,
                         UsuarioRepository usuarios, PedidoRepository pedidos) {
        this.prendas = prendas;
        this.fotos = fotos;
        this.categorias = categorias;
        this.usuarios = usuarios;
        this.pedidos = pedidos;
    }

    @Transactional(readOnly = true)
    public List<PrendaDto> catalogo(String texto, Long categoriaId, String talla) {
        return aDtos(prendas.catalogo(texto.trim().toLowerCase(Locale.ROOT), categoriaId, talla.trim(),
                Limit.of(MAXIMO_CATALOGO)));
    }

    @Transactional(readOnly = true)
    public List<PrendaDto> delVendedor(Long vendedorId) {
        return aDtos(prendas.findByVendedorIdOrderByIdDesc(vendedorId));
    }

    @Transactional(readOnly = true)
    public List<PrendaDto> todas() {
        return aDtos(prendas.findAllByOrderByIdDesc());
    }

    public PrendaDto crear(PrendaRequest req, Long vendedorId) {
        Prenda p = new Prenda();
        p.setVendedor(usuarios.getReferenceById(vendedorId));
        llenar(p, req);
        return PrendaDto.de(prendas.save(p));
    }

    public PrendaDto editar(Long id, PrendaRequest req, Long vendedorId) {
        Prenda p = propiaYDisponible(id, vendedorId);
        llenar(p, req);
        return PrendaDto.de(p);
    }

    public PrendaDto subirFoto(Long id, byte[] datos, Long vendedorId) {
        Prenda p = propiaYDisponible(id, vendedorId);
        if (datos.length > MAXIMO_FOTO_BYTES) {
            throw new IllegalArgumentException("La foto pesa más de 2 MB");
        }
        if (!esJpeg(datos)) {
            throw new IllegalArgumentException("La foto debe ser JPG");
        }
        fotos.save(new Foto(id, datos));
        p.setVersionFoto(System.currentTimeMillis());
        return PrendaDto.de(p);
    }

    @Transactional(readOnly = true)
    public byte[] foto(Long id) {
        return fotos.findById(id).map(Foto::getDatos)
                .orElseThrow(() -> new NoSuchElementException("Esta prenda no tiene foto"));
    }

    public void eliminarPropia(Long id, Long vendedorId) {
        eliminar(propia(id, vendedorId));
    }

    /** Moderacion del SuperAdmin. */
    public void eliminarCualquiera(Long id) {
        eliminar(buscar(id));
    }

    private void eliminar(Prenda p) {
        if (pedidos.existsByPrendaIdAndEstadoNot(p.getId(), EstadoPedido.CANCELADO)) {
            throw new IllegalArgumentException("La prenda está apartada o ya se vendió, no se puede eliminar");
        }
        pedidos.deleteAll(pedidos.findByPrendaId(p.getId()));
        fotos.deleteById(p.getId());
        prendas.delete(p);
    }

    private void llenar(Prenda p, PrendaRequest req) {
        p.setTitulo(req.titulo().trim());
        p.setDescripcion(req.descripcion().trim());
        p.setTalla(req.talla().trim());
        p.setPrecio(req.precio());
        p.setCondicion(req.condicion());
        p.setCategoria(categorias.findById(req.categoriaId())
                .orElseThrow(() -> new NoSuchElementException("La categoría no existe")));
    }

    private Prenda buscar(Long id) {
        return prendas.findById(id).orElseThrow(() -> new NoSuchElementException("La prenda no existe"));
    }

    /** Si es de otro vendedor responde igual que si no existiera. */
    private Prenda propia(Long id, Long vendedorId) {
        Prenda p = buscar(id);
        if (!p.getVendedor().getId().equals(vendedorId)) {
            throw new NoSuchElementException("La prenda no existe");
        }
        return p;
    }

    private Prenda propiaYDisponible(Long id, Long vendedorId) {
        Prenda p = propia(id, vendedorId);
        if (p.getDisponibilidad() != Disponibilidad.DISPONIBLE) {
            throw new IllegalArgumentException("Solo puedes editar prendas disponibles");
        }
        return p;
    }

    private static List<PrendaDto> aDtos(List<Prenda> lista) {
        return lista.stream().map(PrendaDto::de).toList();
    }

    static boolean esJpeg(byte[] d) {
        return d.length > 3 && (d[0] & 0xFF) == 0xFF && (d[1] & 0xFF) == 0xD8 && (d[2] & 0xFF) == 0xFF;
    }
}
