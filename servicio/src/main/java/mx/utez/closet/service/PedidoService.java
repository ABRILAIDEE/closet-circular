package mx.utez.closet.service;

import mx.utez.closet.dto.PedidoDto;
import mx.utez.closet.dto.PedidoRequest;
import mx.utez.closet.model.Disponibilidad;
import mx.utez.closet.model.EstadoPedido;
import mx.utez.closet.model.Pedido;
import mx.utez.closet.model.Prenda;
import mx.utez.closet.model.PuntoEntrega;
import mx.utez.closet.repository.PedidoRepository;
import mx.utez.closet.repository.PrendaRepository;
import mx.utez.closet.repository.PuntoEntregaRepository;
import mx.utez.closet.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.NoSuchElementException;

/** Apartado -> Entregado (la prenda queda vendida) o Cancelado (vuelve al catalogo). Se paga al recibir. */
@Service
@Transactional
public class PedidoService {

    private final PedidoRepository pedidos;
    private final PrendaRepository prendas;
    private final PuntoEntregaRepository puntos;
    private final UsuarioRepository usuarios;

    public PedidoService(PedidoRepository pedidos, PrendaRepository prendas,
                         PuntoEntregaRepository puntos, UsuarioRepository usuarios) {
        this.pedidos = pedidos;
        this.prendas = prendas;
        this.puntos = puntos;
        this.usuarios = usuarios;
    }

    public PedidoDto apartar(PedidoRequest req, Long clienteId) {
        PuntoEntrega punto = puntos.findById(req.puntoId())
                .orElseThrow(() -> new NoSuchElementException("El punto de entrega no existe"));
        if (prendas.apartar(req.prendaId()) == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Alguien más acaba de apartar esta prenda");
        }
        Prenda prenda = prendas.findById(req.prendaId()).orElseThrow();
        if (!prenda.getVendedor().isActivo()) {
            // La excepcion revierte tambien el UPDATE de arriba
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta prenda ya no está a la venta");
        }
        return PedidoDto.paraCliente(pedidos.save(new Pedido(prenda, usuarios.getReferenceById(clienteId), punto)));
    }

    @Transactional(readOnly = true)
    public List<PedidoDto> delCliente(Long clienteId) {
        return pedidos.findByClienteIdOrderByIdDesc(clienteId).stream().map(PedidoDto::paraCliente).toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoDto> delVendedor(Long vendedorId) {
        return pedidos.findByPrendaVendedorIdOrderByIdDesc(vendedorId).stream().map(PedidoDto::paraVendedor).toList();
    }

    public PedidoDto cancelarComoCliente(Long id, Long clienteId) {
        Pedido p = buscar(id);
        validarDueno(p.getCliente().getId(), clienteId);
        cerrar(p, EstadoPedido.CANCELADO, Disponibilidad.DISPONIBLE);
        return PedidoDto.paraCliente(p);
    }

    public PedidoDto cancelarComoVendedor(Long id, Long vendedorId) {
        Pedido p = buscar(id);
        validarDueno(p.getPrenda().getVendedor().getId(), vendedorId);
        cerrar(p, EstadoPedido.CANCELADO, Disponibilidad.DISPONIBLE);
        return PedidoDto.paraVendedor(p);
    }

    public PedidoDto entregar(Long id, Long vendedorId) {
        Pedido p = buscar(id);
        validarDueno(p.getPrenda().getVendedor().getId(), vendedorId);
        cerrar(p, EstadoPedido.ENTREGADO, Disponibilidad.VENDIDA);
        return PedidoDto.paraVendedor(p);
    }

    private static void cerrar(Pedido p, EstadoPedido estado, Disponibilidad disponibilidad) {
        if (p.getEstado() != EstadoPedido.APARTADO) {
            throw new IllegalArgumentException("Este apartado ya está cerrado");
        }
        p.setEstado(estado);
        p.getPrenda().setDisponibilidad(disponibilidad);
    }

    private Pedido buscar(Long id) {
        return pedidos.buscarParaCambiar(id).orElseThrow(PedidoService::noExiste);
    }

    private static void validarDueno(Long dueno, Long quien) {
        if (!dueno.equals(quien)) {
            throw noExiste();
        }
    }

    private static NoSuchElementException noExiste() {
        return new NoSuchElementException("El apartado no existe");
    }
}
