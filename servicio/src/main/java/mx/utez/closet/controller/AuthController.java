package mx.utez.closet.controller;

import jakarta.validation.Valid;
import mx.utez.closet.dto.ApiResponse;
import mx.utez.closet.dto.LoginRequest;
import mx.utez.closet.dto.RegistroRequest;
import mx.utez.closet.dto.SesionDto;
import mx.utez.closet.dto.UsuarioDto;
import mx.utez.closet.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioService usuarios;

    public AuthController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @PostMapping("/login")
    public ApiResponse<SesionDto> login(@Valid @RequestBody LoginRequest req) {
        return ApiResponse.ok(usuarios.login(req));
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<SesionDto> registro(@Valid @RequestBody RegistroRequest req) {
        return ApiResponse.created(usuarios.registrar(req));
    }

    @GetMapping("/yo")
    public ApiResponse<UsuarioDto> yo(Authentication sesion) {
        return ApiResponse.ok(usuarios.ver(Long.valueOf(sesion.getName())));
    }
}
