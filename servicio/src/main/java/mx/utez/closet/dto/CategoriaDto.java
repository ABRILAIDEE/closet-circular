package mx.utez.closet.dto;

import mx.utez.closet.model.Categoria;

public record CategoriaDto(Long id, String nombre) {

    public static CategoriaDto de(Categoria c) {
        return new CategoriaDto(c.getId(), c.getNombre());
    }
}
