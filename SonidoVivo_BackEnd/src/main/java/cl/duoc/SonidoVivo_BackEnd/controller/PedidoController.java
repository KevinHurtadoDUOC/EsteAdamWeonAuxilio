package cl.duoc.SonidoVivo_BackEnd.controller;

import cl.duoc.SonidoVivo_BackEnd.dto.CambiarEstadoPedidoDTO;
import cl.duoc.SonidoVivo_BackEnd.dto.PedidoRequest;
import cl.duoc.SonidoVivo_BackEnd.dto.PedidoResponse;
import cl.duoc.SonidoVivo_BackEnd.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/v1/pedidos", "/api/v1/compras", "/api/pedidos", "/api/compras"})
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Pedidos", description = "Gestión de compras, historial de pedidos y estados")
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    @PostMapping
    @PreAuthorize("hasAnyRole('CLIENTE', 'VENDEDOR')")
    @Operation(summary = "Crear un nuevo pedido y descontar inventario")
    public ResponseEntity<PedidoResponse> crearPedido(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody PedidoRequest request) {
        PedidoResponse nuevo = pedidoService.crearPedido(jwt.getSubject(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    @GetMapping({"/mis-pedidos", "/mis-compras"})
    @PreAuthorize("hasAnyRole('CLIENTE', 'VENDEDOR')")
    @Operation(summary = "Consultar el historial de pedidos del usuario autenticado")
    public ResponseEntity<List<PedidoResponse>> misPedidos(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(pedidoService.listarMisPedidos(jwt.getSubject()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Listar todos los pedidos del sistema (Solo Administrador)")
    public ResponseEntity<List<PedidoResponse>> listarTodos() {
        return ResponseEntity.ok(pedidoService.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener el detalle de un pedido por ID")
    public ResponseEntity<PedidoResponse> buscarPorId(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        String rol = jwt.getClaimAsString("rol");
        return ResponseEntity.ok(pedidoService.buscarPorId(id, jwt.getSubject(), rol));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Actualizar el estado de un pedido (Solo Administrador)")
    public ResponseEntity<PedidoResponse> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody CambiarEstadoPedidoDTO dto) {
        return ResponseEntity.ok(pedidoService.cambiarEstado(id, dto));
    }
}
