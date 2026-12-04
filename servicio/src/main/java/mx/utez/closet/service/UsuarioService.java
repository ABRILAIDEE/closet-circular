package mx.utez.closet.service;

import mx.utez.closet.dto.LoginRequest;
import mx.utez.closet.dto.RegistroRequest;
import mx.utez.closet.dto.SesionDto;
import mx.utez.closet.dto.UsuarioDto;
import mx.utez.closet.dto.UsuarioRequest;
import mx.utez.closet.model.Rol;
import mx.utez.closet.model.Usuario;
import mx.utez.closet.repository.PedidoRepository;
import mx.utez.closet.repository.PrendaRepository;
import mx.utez.closet.repository.UsuarioRepository;
import mx.utez.closet.seguridad.IntentosLogin;
import mx.utez.closet.seguridad.TokenService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

@Service
@Transactional
public class UsuarioService {

    private static final int CONTRASENA_MINIMA = 8;

    private final UsuarioRepository usuarios;
    private final PrendaRepository prendas;
    private final PedidoRepository pedidos;
    private final PasswordEncoder encoder;
    private final TokenService tokens;
    private final IntentosLogin intentos;
    /** Se compara contra este hash si el correo no existe, para tardar lo mismo en ambos casos. */
    private final String hashFalso;

    public UsuarioService(UsuarioRepository usuarios, PrendaRepository prendas, PedidoRepository pedidos,
                          PasswordEncoder encoder,
                          TokenService tokens, IntentosLogin intentos) {
        this.usuarios = usuarios;
        this.prendas = prendas;
        this.pedidos = pedidos;
        this.encoder = encoder;
        this.tokens = tokens;
        this.intentos = intentos;
        this.hashFalso = encoder.encode("no-existe");
    }

    public SesionDto login(LoginRequest req) {
        String correo = normalizar(req.correo());
        if (intentos.bloqueado(correo)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Demasiados intentos. Espera 5 minutos y vuelve a probar");
        }
        Usuario u = usuarios.findByCorreo(correo).orElse(null);
        boolean coincide = encoder.matches(req.contrasena(), u == null ? hashFalso : u.getContrasena());
        if (u == null || !coincide || !u.isActivo()) {
            intentos.fallo(correo);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
        }
        intentos.exito(correo);
        return new SesionDto(tokens.generar(u), UsuarioDto.de(u));
    }

    public SesionDto registrar(RegistroRequest req) {
        String correo = normalizar(req.correo());
        validarCorreoLibre(correo);
        Usuario u = usuarios.save(new Usuario(req.nombre().trim(), correo, encoder.encode(req.contrasena()), 
                req.quieroVender() ? Rol.VENDEDOR : Rol.CLIENTE));
        return new SesionDto(tokens.generar(u), UsuarioDto.de(u));
    }

    @Transactional(readOnly = true)
    public UsuarioDto ver(Long id) {
        return UsuarioDto.de(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto> listar() {
        return usuarios.findAll().stream().map(UsuarioDto::de).toList();
    }

    public UsuarioDto crear(UsuarioRequest req) {
        String correo = normalizar(req.correo());
        validarCorreoLibre(correo);
        validarContrasena(req.contrasena());
        Usuario u = new Usuario(req.nombre().trim(), correo, encoder.encode(req.contrasena()), req.rol());
        u.setActivo(req.activo());
        return UsuarioDto.de(usuarios.save(u));
    }

    public UsuarioDto editar(Long id, UsuarioRequest req, Long quien) {
        Usuario u = buscar(id);
        if (id.equals(quien) && (req.rol() != Rol.SUPERADMIN || !req.activo())) {
            throw new IllegalArgumentException("No puedes quitarte el rol ni desactivar tu propia cuenta");
        }
        String correo = normalizar(req.correo());
        if (!correo.equals(u.getCorreo())) {
            validarCorreoLibre(correo);
        }
        if (req.contrasena() != null && !req.contrasena().isEmpty()) {
            validarContrasena(req.contrasena());
            u.setContrasena(encoder.encode(req.contrasena()));
        }
        u.setNombre(req.nombre().trim());
        u.setCorreo(correo);
        u.setRol(req.rol());
        u.setActivo(req.activo());
        return UsuarioDto.de(u);
    }

    public void eliminar(Long id, Long quien) {
        if (id.equals(quien)) {
            throw new IllegalArgumentException("No puedes eliminar tu propia cuenta");
        }
        Usuario u = buscar(id);
        if (prendas.existsByVendedorId(id) || pedidos.existsByClienteId(id)) {
            throw new IllegalArgumentException("Esta cuenta tiene prendas o apartados. Desactívala en lugar de eliminarla");
        }
        usuarios.delete(u);
    }

    private Usuario buscar(Long id) {
        return usuarios.findById(id).orElseThrow(() -> new NoSuchElementException("El usuario no existe"));
    }

    private void validarCorreoLibre(String correo) {
        if (usuarios.existsByCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya hay una cuenta con ese correo");
        }
    }

    private static void validarContrasena(String contrasena) {
        if (contrasena == null || contrasena.length() < CONTRASENA_MINIMA) {
            throw new IllegalArgumentException("La contraseña debe tener al menos " + CONTRASENA_MINIMA + " caracteres");
        }
    }

    private static String normalizar(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }
}
