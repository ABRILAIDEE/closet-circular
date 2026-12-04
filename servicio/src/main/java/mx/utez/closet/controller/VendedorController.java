package mx.utez.closet.controller;

import jakarta.validation.Valid;
import mx.utez.closet.dto.ApiResponse;
import mx.utez.closet.dto.PedidoDto;
import mx.utez.closet.dto.PrendaDto;
import mx.utez.closet.dto.PrendaRequest;
import mx.utez.closet.service.PedidoService;
import mx.utez.closet.service.PrendaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vendedor")
public class VendedorController {

    private final PrendaService prendas;
    private final PedidoService pedidos;

    public VendedorController(PrendaService prendas, PedidoService pedidos) {
        this.prendas = prendas;
        this.pedidos = pedidos;
    }

    @GetMapping("/prendas")
    public ApiResponse<List<PrendaDto>> misPrendas(Authentication sesion) {
        return ApiResponse.ok(prendas.delVendedor(id(sesion)));
    }

    @PostMapping("/prendas")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PrendaDto> crear(@Valid @RequestBody PrendaRequest req, Authentication sesion) {
        return ApiResponse.created(prendas.crear(req, id(sesion)));
    }

    @PutMapping("/prendas/{id}")
    public ApiResponse<PrendaDto> editar(@PathVariable Long id, @Valid @RequestBody PrendaRequest req, Authentication sesion) {
        return ApiResponse.ok(prendas.editar(id, req, id(sesion)));
    }

    @PutMapping(value = "/prendas/{id}/foto", consumes = MediaType.IMAGE_JPEG_VALUE)
    public ApiResponse<PrendaDto> foto(@PathVariable Long id, @RequestBody byte[] datos, Authentication sesion) {
        return ApiResponse.ok(prendas.subirFoto(id, datos, id(sesion)));
    }

    @DeleteMapping("/prendas/{id}")
    public ApiResponse<Void> eliminar(@PathVariable Long id, Authentication sesion) {
        prendas.eliminarPropia(id, id(sesion));
        return ApiResponse.ok(null);
    }

    @GetMapping("/pedidos")
    public ApiResponse<List<PedidoDto>> pedidos(Authentication sesion) {
        return ApiResponse.ok(pedidos.delVendedor(id(sesion)));
    }

    @PostMapping("/pedidos/{id}/entregar")
    public ApiResponse<PedidoDto> entregar(@PathVariable Long id, Authentication sesion) {
        return ApiResponse.ok(pedidos.entregar(id, id(sesion)));
    }

    @PostMapping("/pedidos/{id}/cancelar")
    public ApiResponse<PedidoDto> cancelar(@PathVariable Long id, Authentication sesion) {
        return ApiResponse.ok(pedidos.cancelarComoVendedor(id, id(sesion)));
    }

    private static Long id(Authentication sesion) {
        return Long.valueOf(sesion.getName());
    }
}
