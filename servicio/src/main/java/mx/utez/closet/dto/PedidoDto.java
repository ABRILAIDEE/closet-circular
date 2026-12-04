package mx.utez.closet.dto;

import mx.utez.closet.model.EstadoPedido;
import mx.utez.closet.model.Pedido;
import mx.utez.closet.model.Usuario;

import java.math.BigDecimal;
import java.time.ZoneId;

/** contacto: la otra persona del trato (el vendedor para el cliente y viceversa). */
public record PedidoDto(Long id, Long prendaId, String prenda, String talla, BigDecimal precio, Long versionFoto,
                        EstadoPedido estado, String punto, String direccion, String contacto, String correoContacto,
                        String creadoEn) {

    public static PedidoDto paraCliente(Pedido p) {
        return de(p, p.getPrenda().getVendedor());
    }

    public static PedidoDto paraVendedor(Pedido p) {
        return de(p, p.getCliente());
    }

    private static PedidoDto de(Pedido p, Usuario contacto) {
        return new PedidoDto(p.getId(), p.getPrenda().getId(), p.getPrenda().getTitulo(), p.getPrenda().getTalla(),
                p.getPrenda().getPrecio(), p.getPrenda().getVersionFoto(), p.getEstado(),
                p.getPunto().getNombre(), p.getPunto().getDireccion(), contacto.getNombre(), contacto.getCorreo(),
                p.getCreadoEn().atZone(ZoneId.systemDefault()).toInstant().toString());
    }
}
