package mx.utez.closet.controller;

import mx.utez.closet.dto.ApiResponse;
import mx.utez.closet.dto.CategoriaDto;
import mx.utez.closet.dto.PrendaDto;
import mx.utez.closet.dto.PuntoDto;
import mx.utez.closet.service.CatalogoService;
import mx.utez.closet.service.PrendaService;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.List;

/** Lo que se puede ver sin cuenta. */
@RestController
public class TiendaController {

    private final PrendaService prendas;
    private final CatalogoService catalogo;

    public TiendaController(PrendaService prendas, CatalogoService catalogo) {
        this.prendas = prendas;
        this.catalogo = catalogo;
    }

    /** Jenkins lo llama al final del pipeline: solo responde 200 si MySQL contesta. */
    @GetMapping("/health")
    public ApiResponse<String> health() {
        catalogo.categorias();
        return ApiResponse.ok("UP");
    }

    @GetMapping("/prendas")
    public ApiResponse<List<PrendaDto>> prendas(@RequestParam(defaultValue = "") String texto,
                                                @RequestParam(required = false) Long categoriaId,
                                                @RequestParam(defaultValue = "") String talla) {
        return ApiResponse.ok(prendas.catalogo(texto, categoriaId, talla));
    }

    /** El front agrega ?v=versionFoto, por eso el navegador la puede guardar. */
    @GetMapping("/prendas/{id}/foto")
    public ResponseEntity<byte[]> foto(@PathVariable Long id) {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic())
                .body(prendas.foto(id));
    }

    @GetMapping("/categorias")
    public ApiResponse<List<CategoriaDto>> categorias() {
        return ApiResponse.ok(catalogo.categorias());
    }

    @GetMapping("/puntos")
    public ApiResponse<List<PuntoDto>> puntos() {
        return ApiResponse.ok(catalogo.puntos());
    }
}
