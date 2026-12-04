package mx.utez.closet.controller;

import jakarta.validation.Valid;
import mx.utez.closet.dto.*;
import mx.utez.closet.service.CatalogoService;
import mx.utez.closet.service.PrendaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminCatalogoController {

    private final CatalogoService catalogo;
    private final PrendaService prendas;

    public AdminCatalogoController(CatalogoService catalogo, PrendaService prendas) {
        this.catalogo = catalogo;
        this.prendas = prendas;
    }

    @PostMapping("/categorias")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CategoriaDto> crearCategoria(@Valid @RequestBody CategoriaRequest req) {
        return ApiResponse.created(catalogo.crearCategoria(req));
    }

    @PutMapping("/categorias/{id}")
    public ApiResponse<CategoriaDto> editarCategoria(@PathVariable Long id, @Valid @RequestBody CategoriaRequest req) {
        return ApiResponse.ok(catalogo.editarCategoria(id, req));
    }

    @DeleteMapping("/categorias/{id}")
    public ApiResponse<Void> eliminarCategoria(@PathVariable Long id) {
        catalogo.eliminarCategoria(id);
        return ApiResponse.ok(null);
    }

    @PostMapping("/puntos")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PuntoDto> crearPunto(@Valid @RequestBody PuntoRequest req) {
        return ApiResponse.created(catalogo.crearPunto(req));
    }

    @PutMapping("/puntos/{id}")
    public ApiResponse<PuntoDto> editarPunto(@PathVariable Long id, @Valid @RequestBody PuntoRequest req) {
        return ApiResponse.ok(catalogo.editarPunto(id, req));
    }

    @DeleteMapping("/puntos/{id}")
    public ApiResponse<Void> eliminarPunto(@PathVariable Long id) {
        catalogo.eliminarPunto(id);
        return ApiResponse.ok(null);
    }

    @GetMapping("/prendas")
    public ApiResponse<List<PrendaDto>> prendas() {
        return ApiResponse.ok(prendas.todas());
    }

    @DeleteMapping("/prendas/{id}")
    public ApiResponse<Void> eliminarPrenda(@PathVariable Long id) {
        prendas.eliminarCualquiera(id);
        return ApiResponse.ok(null);
    }
}
