package cl.duoc.SonidoVivo_BackEnd.controller;

import cl.duoc.SonidoVivo_BackEnd.dto.AuthResponse;
import cl.duoc.SonidoVivo_BackEnd.dto.LoginRequest;
import cl.duoc.SonidoVivo_BackEnd.dto.ProfileUpdateRequest;
import cl.duoc.SonidoVivo_BackEnd.dto.RefreshTokenRequest;
import cl.duoc.SonidoVivo_BackEnd.dto.RegisterRequest;
import cl.duoc.SonidoVivo_BackEnd.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/api/auth", "/api/v1/auth"})
@Tag(name = "Autenticación", description = "Endpoints para registro, inicio de sesión, refresh token y perfil")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping({"/register", "/registro"})
    @Operation(summary = "Registrar un nuevo cliente")
    public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegisterRequest datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(datos));
    }

    @PostMapping({"/login", "/iniciar-sesion"})
    @Operation(summary = "Iniciar sesión y obtener tokens JWT")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest datos) {
        return ResponseEntity.ok(authService.login(datos));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar access token usando refresh token")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "Revocar refresh token y cerrar sesión")
    public ResponseEntity<Void> logout(@RequestBody(required = false) RefreshTokenRequest request) {
        authService.logout(request != null ? request.getRefreshToken() : null);
        return ResponseEntity.noContent().build();
    }

    @GetMapping({"/me", "/perfil"})
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Obtener perfil del usuario autenticado")
    public ResponseEntity<AuthResponse> obtenerPerfil(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(authService.obtenerPerfil(jwt.getSubject()));
    }

    @PutMapping({"/profile", "/perfil"})
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Actualizar perfil del usuario autenticado")
    public ResponseEntity<AuthResponse> actualizarPerfil(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ProfileUpdateRequest request) {
        return ResponseEntity.ok(authService.actualizarPerfil(jwt.getSubject(), request));
    }
}
