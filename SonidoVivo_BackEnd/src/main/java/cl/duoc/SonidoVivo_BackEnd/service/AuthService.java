package cl.duoc.SonidoVivo_BackEnd.service;

import cl.duoc.SonidoVivo_BackEnd.dto.AuthResponse;
import cl.duoc.SonidoVivo_BackEnd.dto.LoginRequest;
import cl.duoc.SonidoVivo_BackEnd.dto.ProfileUpdateRequest;
import cl.duoc.SonidoVivo_BackEnd.dto.RefreshTokenRequest;
import cl.duoc.SonidoVivo_BackEnd.dto.RegisterRequest;
import cl.duoc.SonidoVivo_BackEnd.model.RefreshToken;
import cl.duoc.SonidoVivo_BackEnd.model.Rol;
import cl.duoc.SonidoVivo_BackEnd.model.Usuario;
import cl.duoc.SonidoVivo_BackEnd.repository.RefreshTokenRepository;
import cl.duoc.SonidoVivo_BackEnd.repository.UsuarioRepository;
import cl.duoc.SonidoVivo_BackEnd.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

@Service
public class AuthService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UsuarioRepository usuarioRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final long refreshExpirationDays;

    public AuthService(
            UsuarioRepository usuarioRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${app.jwt.refresh-expiration-days:7}") long refreshExpirationDays) {
        this.usuarioRepository = usuarioRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshExpirationDays = refreshExpirationDays;
    }

    @Transactional
    public AuthResponse registrar(RegisterRequest datos) {
        String email = normalizarEmail(datos.getEmail());

        if (usuarioRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este correo electrónico ya se encuentra registrado."
            );
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(datos.getNombre().trim());
        usuario.setApellido(limpiarOpcional(datos.getApellido()));
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(datos.getPassword()));
        usuario.setFechaNacimiento(datos.getFechaNacimiento());
        usuario.setDireccion(limpiarOpcional(datos.getDireccion()));
        usuario.setRegion(limpiarOpcional(datos.getRegion()));
        usuario.setGenero(limpiarOpcional(datos.getGenero()));
        usuario.setRol(Rol.CLIENTE);
        usuario.setActivo(true);

        Usuario guardado = usuarioRepository.save(usuario);
        return emitirTokens(guardado);
    }

    @Transactional
    public AuthResponse login(LoginRequest datos) {
        String email = normalizarEmail(datos.getEmail());

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Correo o contraseña incorrectos."
                ));

        if (!passwordEncoder.matches(datos.getPassword(), usuario.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Correo o contraseña incorrectos."
            );
        }

        if (Boolean.FALSE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Tu cuenta se encuentra desactivada. Contacta al administrador."
            );
        }

        return emitirTokens(usuario);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        String hash = hashToken(request.getRefreshToken().trim());
        RefreshToken tokenGuardado = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Refresh token inválido."
                ));

        if (tokenGuardado.isRevoked() || tokenGuardado.getExpiresAt().isBefore(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "El refresh token ha expirado o fue revocado."
            );
        }

        Usuario usuario = tokenGuardado.getUsuario();
        if (Boolean.FALSE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Tu cuenta se encuentra desactivada."
            );
        }

        tokenGuardado.setRevoked(true);
        refreshTokenRepository.save(tokenGuardado);

        return emitirTokens(usuario);
    }

    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }
        String hash = hashToken(refreshToken.trim());
        refreshTokenRepository.findByTokenHash(hash).ifPresent(token -> {
            if (!token.isRevoked()) {
                token.setRevoked(true);
                refreshTokenRepository.save(token);
            }
        });
    }

    @Transactional(readOnly = true)
    public AuthResponse obtenerPerfil(String email) {
        Usuario usuario = usuarioRepository.findByEmail(normalizarEmail(email))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado."
                ));
        return mapearAuthResponse(usuario, null, null);
    }

    @Transactional
    public AuthResponse actualizarPerfil(String emailActual, ProfileUpdateRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(normalizarEmail(emailActual))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado."
                ));

        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String nuevoEmail = normalizarEmail(request.getEmail());
            if (!nuevoEmail.equals(usuario.getEmail()) && usuarioRepository.existsByEmail(nuevoEmail)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Este correo electrónico ya está en uso."
                );
            }
            usuario.setEmail(nuevoEmail);
        }

        usuario.setNombre(request.getNombre().trim());
        if (request.getApellido() != null) {
            usuario.setApellido(limpiarOpcional(request.getApellido()));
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

        Usuario actualizado = usuarioRepository.save(usuario);
        refreshTokenRepository.revocarTodosPorUsuario(actualizado.getId());

        return emitirTokens(actualizado);
    }

    private AuthResponse emitirTokens(Usuario usuario) {
        String accessToken = jwtService.generarToken(usuario);
        String rawRefreshToken = generarTokenAleatorio();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setTokenHash(hashToken(rawRefreshToken));
        refreshToken.setUsuario(usuario);
        refreshToken.setCreatedAt(Instant.now());
        refreshToken.setExpiresAt(Instant.now().plus(Duration.ofDays(refreshExpirationDays)));
        refreshToken.setRevoked(false);
        refreshTokenRepository.save(refreshToken);

        return mapearAuthResponse(usuario, accessToken, rawRefreshToken);
    }

    private AuthResponse mapearAuthResponse(Usuario usuario, String accessToken, String refreshToken) {
        AuthResponse response = new AuthResponse();
        response.setToken(accessToken);
        response.setTipo("Bearer");
        response.setRefreshToken(refreshToken);
        response.setNombre(usuario.getNombre());
        response.setEmail(usuario.getEmail());
        response.setRol(usuario.getRol().name());
        response.setId(usuario.getId());
        response.setApellido(usuario.getApellido());
        response.setFechaNacimiento(usuario.getFechaNacimiento());
        response.setDireccion(usuario.getDireccion());
        response.setRegion(usuario.getRegion());
        response.setGenero(usuario.getGenero());
        return response;
    }

    private static String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String limpiarOpcional(String valor) {
        return valor != null ? valor.trim() : null;
    }

    private static String generarTokenAleatorio() {
        byte[] bytes = new byte[48];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 no disponible", e);
        }
    }
}
