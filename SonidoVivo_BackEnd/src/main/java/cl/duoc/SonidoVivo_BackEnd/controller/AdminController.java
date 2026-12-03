package cl.duoc.SonidoVivo_BackEnd.controller;

import cl.duoc.SonidoVivo_BackEnd.dto.AdminUsuarioRequest;
import cl.duoc.SonidoVivo_BackEnd.dto.CambiarRolDTO;
import cl.duoc.SonidoVivo_BackEnd.dto.ReporteResponse;
import cl.duoc.SonidoVivo_BackEnd.dto.UsuarioResponse;
import cl.duoc.SonidoVivo_BackEnd.service.ReporteService;
import cl.duoc.SonidoVivo_BackEnd.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/v1/admin", "/api/admin"})
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMINISTRADOR')")
@Tag(name = "Administración", description = "Gestión administrativa de usuarios y reportes de ventas")
public class AdminController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ReporteService reporteService;

    @GetMapping
    @Operation(summary = "Resumen de bienvenida al panel administrativo")
    public Map<String, String> obtenerPanel() {
        return Map.of(
                "mensaje", "Bienvenido al panel administrador de SonidoVivo",
                "contenido", "Información exclusiva para ADMINISTRADOR"
        );
    }

    @GetMapping({"/dashboard", "/reportes"})
    @Operation(summary = "Obtener métricas y productos más vendidos por período")
    public ResponseEntity<ReporteResponse> obtenerReporte(
            @RequestParam(defaultValue = "SEMANA") String periodo) {
        return ResponseEntity.ok(reporteService.generarReporte(periodo));
    }

    @GetMapping("/usuarios")
    @Operation(summary = "Listar todos los usuarios registrados")
    public ResponseEntity<List<UsuarioResponse>> listarUsuarios() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    @GetMapping("/usuarios/{id}")
    @Operation(summary = "Obtener usuario por ID")
    public ResponseEntity<UsuarioResponse> buscarUsuario(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    @PostMapping("/usuarios")
    @Operation(summary = "Crear un nuevo usuario")
    public ResponseEntity<UsuarioResponse> crearUsuario(@Valid @RequestBody AdminUsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(request));
    }

    @PutMapping("/usuarios/{id}")
    @Operation(summary = "Actualizar un usuario existente")
    public ResponseEntity<UsuarioResponse> actualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody AdminUsuarioRequest request) {
        return ResponseEntity.ok(usuarioService.actualizar(id, request));
    }

    @PatchMapping("/usuarios/{id}/rol")
    @Operation(summary = "Cambiar el rol de un usuario")
    public ResponseEntity<UsuarioResponse> cambiarRol(
            @PathVariable Long id,
            @Valid @RequestBody CambiarRolDTO dto) {
        return ResponseEntity.ok(usuarioService.cambiarRol(id, dto.getRol()));
    }

    @PatchMapping("/usuarios/{id}/estado")
    @Operation(summary = "Activar o desactivar la cuenta de un usuario")
    public ResponseEntity<UsuarioResponse> cambiarEstado(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Boolean> body) {
        Boolean activo = (body != null && body.containsKey("activo")) ? body.get("activo") : null;
        return ResponseEntity.ok(usuarioService.cambiarEstado(id, activo));
    }

    @DeleteMapping("/usuarios/{id}")
    @Operation(summary = "Eliminar un usuario (si no tiene pedidos asociados)")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
        usuarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
