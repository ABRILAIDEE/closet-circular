package mx.utez.closet.dto;

import mx.utez.closet.model.Rol;
import mx.utez.closet.model.Usuario;

/** Lo que ve el front de un usuario: nunca incluye la contrasena. */
public record UsuarioDto(Long id, String nombre, String correo, Rol rol, boolean activo) {

    public static UsuarioDto de(Usuario u) {
        return new UsuarioDto(u.getId(), u.getNombre(), u.getCorreo(), u.getRol(), u.isActivo());
    }
}
