package mx.utez.closet.dto;

import mx.utez.closet.model.Condicion;
import mx.utez.closet.model.Disponibilidad;
import mx.utez.closet.model.Prenda;

import java.math.BigDecimal;

/** El catalogo es publico: del vendedor solo se muestra el nombre, nunca su correo. */
public record PrendaDto(Long id, String titulo, String descripcion, String talla, BigDecimal precio,
                        Condicion condicion, Disponibilidad disponibilidad, Long categoriaId, String categoria,
                        String vendedor, Long versionFoto) {

    public static PrendaDto de(Prenda p) {
        return new PrendaDto(p.getId(), p.getTitulo(), p.getDescripcion(), p.getTalla(), p.getPrecio(),
                p.getCondicion(), p.getDisponibilidad(), p.getCategoria().getId(), p.getCategoria().getNombre(),
                p.getVendedor().getNombre(), p.getVersionFoto());
    }
}
