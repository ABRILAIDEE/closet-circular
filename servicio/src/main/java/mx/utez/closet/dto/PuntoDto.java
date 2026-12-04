package mx.utez.closet.dto;

import mx.utez.closet.model.PuntoEntrega;

public record PuntoDto(Long id, String nombre, String direccion) {

    public static PuntoDto de(PuntoEntrega p) {
        return new PuntoDto(p.getId(), p.getNombre(), p.getDireccion());
    }
}
