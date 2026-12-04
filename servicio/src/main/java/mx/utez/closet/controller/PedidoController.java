package mx.utez.closet.controller;

import jakarta.validation.Valid;
import mx.utez.closet.dto.ApiResponse;
import mx.utez.closet.dto.PedidoDto;
import mx.utez.closet.dto.PedidoRequest;
import mx.utez.closet.service.PedidoService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Apartados del cliente. */
@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidos;

    public PedidoController(PedidoService pedidos) {
        this.pedidos = pedidos;
    }

    @GetMapping
    public ApiResponse<List<PedidoDto>> mios(Authentication sesion) {
        return ApiResponse.ok(pedidos.delCliente(Long.valueOf(sesion.getName())));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PedidoDto> apartar(@Valid @RequestBody PedidoRequest req, Authentication sesion) {
        return ApiResponse.created(pedidos.apartar(req, Long.valueOf(sesion.getName())));
    }

    @PostMapping("/{id}/cancelar")
    public ApiResponse<PedidoDto> cancelar(@PathVariable Long id, Authentication sesion) {
        return ApiResponse.ok(pedidos.cancelarComoCliente(id, Long.valueOf(sesion.getName())));
    }
}
