package cl.duoc.SonidoVivo_BackEnd.service;

import cl.duoc.SonidoVivo_BackEnd.dto.AdminUsuarioRequest;
import cl.duoc.SonidoVivo_BackEnd.dto.UsuarioResponse;
import cl.duoc.SonidoVivo_BackEnd.model.Rol;
import cl.duoc.SonidoVivo_BackEnd.model.Usuario;
import cl.duoc.SonidoVivo_BackEnd.repository.PedidoRepository;
import cl.duoc.SonidoVivo_BackEnd.repository.RefreshTokenRepository;
import cl.duoc.SonidoVivo_BackEnd.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<UsuarioResponse> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(this::mapearResponse)
                .toList();
    }

    public UsuarioResponse buscarPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
        return mapearResponse(usuario);
    }

    @Transactional
    public UsuarioResponse crear(AdminUsuarioRequest request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este correo electrónico ya se encuentra registrado.");
        }

        if (request.getPassword() == null || request.getPassword().length() < 8 || request.getPassword().length() > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña debe tener entre 8 y 72 caracteres.");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre().trim());
        usuario.setApellido(limpiarOpcional(request.getApellido()));
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setFechaNacimiento(request.getFechaNacimiento());
        usuario.setDireccion(limpiarOpcional(request.getDireccion()));
        usuario.setRegion(limpiarOpcional(request.getRegion()));
        usuario.setGenero(limpiarOpcional(request.getGenero()));
        usuario.setRol(Rol.fromString(request.getRol()));
        usuario.setActivo(request.getActivo() != null ? request.getActivo() : true);

        return mapearResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, AdminUsuarioRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (!email.equals(usuario.getEmail()) && usuarioRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este correo electrónico ya se encuentra registrado.");
        }

        usuario.setNombre(request.getNombre().trim());
        if (request.getApellido() != null) {
            usuario.setApellido(limpiarOpcional(request.getApellido()));
        }
        usuario.setEmail(email);

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            if (request.getPassword().length() < 8 || request.getPassword().length() > 72) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña debe tener entre 8 y 72 caracteres.");
            }
            usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        if (request.getFechaNacimiento() != null) {
            usuario.setFechaNacimiento(request.getFechaNacimiento());
        }
        if (request.getDireccion() != null) {
            usuario.setDireccion(limpiarOpcional(request.getDireccion()));
        }
        if (request.getRegion() != null) {
            usuario.setRegion(limpiarOpcional(request.getRegion()));
        }
        if (request.getGenero() != null) {
            usuario.setGenero(limpiarOpcional(request.getGenero()));
        }

        usuario.setRol(Rol.fromString(request.getRol()));
        if (request.getActivo() != null) {
            usuario.setActivo(request.getActivo());
        }

        return mapearResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse cambiarRol(Long id, String rolStr) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
        usuario.setRol(Rol.fromString(rolStr));
        return mapearResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse cambiarEstado(Long id, Boolean activo) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
        usuario.setActivo(activo != null ? activo : !Boolean.TRUE.equals(usuario.getActivo()));
        return mapearResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public void eliminar(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));

        if (pedidoRepository.existsByUsuarioId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar un usuario con historial de pedidos."
            );
        }

        refreshTokenRepository.deleteByUsuarioId(id);
        usuarioRepository.delete(usuario);
    }

    private UsuarioResponse mapearResponse(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getEmail(),
                usuario.getFechaNacimiento(),
                usuario.getDireccion(),
                usuario.getRegion(),
                usuario.getGenero(),
                usuario.getRol().name(),
                usuario.getActivo()
        );
    }

    private static String limpiarOpcional(String valor) {
        return valor != null ? valor.trim() : null;
    }
}
