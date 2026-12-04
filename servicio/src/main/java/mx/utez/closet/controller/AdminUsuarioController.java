package mx.utez.closet.controller;

import jakarta.validation.Valid;
import mx.utez.closet.dto.ApiResponse;
import mx.utez.closet.dto.UsuarioDto;
import mx.utez.closet.dto.UsuarioRequest;
import mx.utez.closet.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/usuarios")
public class AdminUsuarioController {

    private final UsuarioService usuarios;

    public AdminUsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping
    public ApiResponse<List<UsuarioDto>> listar() {
        return ApiResponse.ok(usuarios.listar());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UsuarioDto> crear(@Valid @RequestBody UsuarioRequest req) {
        return ApiResponse.created(usuarios.crear(req));
    }

    @PutMapping("/{id}")
    public ApiResponse<UsuarioDto> editar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest req, Authentication sesion) {
        return ApiResponse.ok(usuarios.editar(id, req, Long.valueOf(sesion.getName())));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> eliminar(@PathVariable Long id, Authentication sesion) {
        usuarios.eliminar(id, Long.valueOf(sesion.getName()));
        return ApiResponse.ok(null);
    }
}
