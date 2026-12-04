package mx.utez.closet.config;

import mx.utez.closet.dto.CategoriaRequest;
import mx.utez.closet.dto.PrendaRequest;
import mx.utez.closet.dto.PuntoRequest;
import mx.utez.closet.dto.UsuarioRequest;
import mx.utez.closet.model.Condicion;
import mx.utez.closet.model.Rol;
import mx.utez.closet.repository.CategoriaRepository;
import mx.utez.closet.service.CatalogoService;
import mx.utez.closet.service.PrendaService;
import mx.utez.closet.service.UsuarioService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Solo local y test (ENV_DATOS_EJEMPLO=true). Las cuentas vendedora@ejemplo.mx y
 * cliente@ejemplo.mx usan la misma contrasena que el SuperAdmin de ese ambiente.
 */
@Component
@ConditionalOnProperty(name = "closet.datos-ejemplo", havingValue = "true")
public class DatosEjemplo implements CommandLineRunner {

    private final CategoriaRepository categorias;
    private final CatalogoService catalogo;
    private final PrendaService prendas;
    private final UsuarioService usuarios;
    private final String contrasena;

    public DatosEjemplo(CategoriaRepository categorias, CatalogoService catalogo, PrendaService prendas,
                        UsuarioService usuarios, @Value("${closet.admin.contrasena}") String contrasena) {
        this.categorias = categorias;
        this.catalogo = catalogo;
        this.prendas = prendas;
        this.usuarios = usuarios;
        this.contrasena = contrasena;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (categorias.count() > 0) {
            return;
        }
        Long chamarras = categoria("Chamarras");
        Long pantalones = categoria("Pantalones");
        Long playeras = categoria("Playeras");
        Long vestidos = categoria("Vestidos");
        catalogo.crearPunto(new PuntoRequest("Entrada UTEZ", "Av. Universidad Tecnológica 1, Emiliano Zapata"));
        catalogo.crearPunto(new PuntoRequest("Zócalo de Cuernavaca", "Centro, Cuernavaca"));

        Long vendedora = usuario("Vendedora de prueba", "vendedora@ejemplo.mx", Rol.VENDEDOR);
        usuario("Cliente de prueba", "cliente@ejemplo.mx", Rol.CLIENTE);

        prenda(vendedora, vestidos, "Vestido floral midi", "Manga corta, forro completo. Lo usé dos veces.", "M", "180", Condicion.COMO_NUEVA);
        prenda(vendedora, playeras, "Playera de algodón blanca", "Básica, sin manchas.", "S", "60", Condicion.BUENA);
        prenda(vendedora, pantalones, "Jeans rectos azules", "Tiro alto. Bastilla con desgaste.", "28", "150", Condicion.CON_DETALLES);
        prenda(vendedora, chamarras, "Chamarra de mezclilla", "Botones completos, bolsas internas.", "L", "250", Condicion.BUENA);
    }

    private Long categoria(String nombre) {
        return catalogo.crearCategoria(new CategoriaRequest(nombre)).id();
    }

    private Long usuario(String nombre, String correo, Rol rol) {
        return usuarios.crear(new UsuarioRequest(nombre, correo, contrasena, rol, true)).id();
    }

    private void prenda(Long vendedor, Long categoria, String titulo, String descripcion, String talla,
                        String precio, Condicion condicion) {
        prendas.crear(new PrendaRequest(titulo, descripcion, talla, new BigDecimal(precio), condicion, categoria), vendedor);
    }
}
