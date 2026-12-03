package cl.duoc.SonidoVivo_BackEnd.service;

import cl.duoc.SonidoVivo_BackEnd.dto.CambiarEstadoPedidoDTO;
import cl.duoc.SonidoVivo_BackEnd.dto.DetallePedidoDTO;
import cl.duoc.SonidoVivo_BackEnd.dto.ItemPedidoRequest;
import cl.duoc.SonidoVivo_BackEnd.dto.PedidoRequest;
import cl.duoc.SonidoVivo_BackEnd.dto.PedidoResponse;
import cl.duoc.SonidoVivo_BackEnd.model.DetallePedido;
import cl.duoc.SonidoVivo_BackEnd.model.EstadoPedido;
import cl.duoc.SonidoVivo_BackEnd.model.Pedido;
import cl.duoc.SonidoVivo_BackEnd.model.Producto;
import cl.duoc.SonidoVivo_BackEnd.model.Usuario;
import cl.duoc.SonidoVivo_BackEnd.repository.PedidoRepository;
import cl.duoc.SonidoVivo_BackEnd.repository.ProductoRepository;
import cl.duoc.SonidoVivo_BackEnd.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Transactional
    public PedidoResponse crearPedido(String emailUsuario, PedidoRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tu carrito está vacío.");
        }

        Usuario usuario = usuarioRepository.findByEmail(emailUsuario.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));

        // Agrupa cantidades por producto para evitar bloqueos duplicados y validar el total requerido
        Map<String, Integer> cantidadesPorProducto = new LinkedHashMap<>();
        for (ItemPedidoRequest item : request.getItems()) {
            String prodId = item.getProductoId().trim();
            cantidadesPorProducto.merge(prodId, item.getCantidad(), Integer::sum);
        }

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado(EstadoPedido.PENDIENTE);
        String direccion = (request.getDireccion() != null && !request.getDireccion().isBlank())
                ? request.getDireccion().trim()
                : (usuario.getDireccion() != null ? usuario.getDireccion() : "");
        pedido.setDireccion(direccion);

        int total = 0;
        List<DetallePedido> detalles = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : cantidadesPorProducto.entrySet()) {
            String productoId = entry.getKey();
            int cantidad = entry.getValue();

            Producto producto = productoRepository.findByIdForUpdate(productoId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Producto no encontrado: " + productoId
                    ));

            if (producto.getStock() < cantidad) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No hay stock suficiente para " + producto.getNombre() + ". Disponible: " + producto.getStock()
                );
            }

            producto.setStock(producto.getStock() - cantidad);
            productoRepository.save(producto);

            int precioUnitario = producto.getPrecio();
            int subtotal = precioUnitario * cantidad;
            total += subtotal;

            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setProductoIdSnapshot(producto.getId());
            detalle.setNombreProducto(producto.getNombre());
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(precioUnitario);
            detalle.setSubtotal(subtotal);
            detalles.add(detalle);
        }

        pedido.setTotal(total);
        pedido.setDetalles(detalles);

        Pedido guardado = pedidoRepository.save(pedido);
        return mapearPedidoResponse(guardado);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarMisPedidos(String emailUsuario) {
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
        return pedidoRepository.findByUsuarioIdOrderByFechaDesc(usuario.getId()).stream()
                .map(this::mapearPedidoResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos() {
        return pedidoRepository.findAllByOrderByFechaDesc().stream()
                .map(this::mapearPedidoResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscarPorId(Long id, String emailUsuario, String rolUsuario) {
        Pedido pedido = pedidoRepository.findWithDetallesById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado."));

        boolean esAdmin = "ADMINISTRADOR".equalsIgnoreCase(rolUsuario);
        boolean esPropietario = pedido.getUsuario().getEmail().equalsIgnoreCase(emailUsuario);
        if (!esAdmin && !esPropietario) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes permisos para ver este pedido.");
        }

        return mapearPedidoResponse(pedido);
    }

    @Transactional
    public PedidoResponse cambiarEstado(Long id, CambiarEstadoPedidoDTO dto) {
        Pedido pedido = pedidoRepository.findWithDetallesById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado."));

        EstadoPedido nuevoEstado = EstadoPedido.fromString(dto.getEstado());
        if (!pedido.getEstado().puedeTransicionarA(nuevoEstado)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transición de estado no permitida: de " + pedido.getEstado() + " a " + nuevoEstado
            );
        }

        if (nuevoEstado == EstadoPedido.CANCELADA) {
            for (DetallePedido detalle : pedido.getDetalles()) {
                productoRepository.findByIdForUpdate(detalle.getProductoIdSnapshot())
                        .ifPresent(producto -> {
                            producto.setStock(producto.getStock() + detalle.getCantidad());
                            productoRepository.save(producto);
                        });
            }
        }

        pedido.setEstado(nuevoEstado);
        Pedido actualizado = pedidoRepository.save(pedido);
        return mapearPedidoResponse(actualizado);
    }

    private PedidoResponse mapearPedidoResponse(Pedido pedido) {
        Usuario u = pedido.getUsuario();
        String nombreCompleto = u.getNombre()
                + (u.getApellido() != null && !u.getApellido().isBlank() ? " " + u.getApellido() : "");

        List<DetallePedidoDTO> detallesDto = pedido.getDetalles().stream()
                .map(d -> new DetallePedidoDTO(
                        d.getProductoIdSnapshot(),
                        d.getNombreProducto(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getSubtotal()
                ))
                .toList();

        return new PedidoResponse(
                pedido.getId(),
                pedido.getFecha(),
                pedido.getEstado(),
                pedido.getTotal(),
                u.getId(),
                nombreCompleto.trim(),
                u.getEmail(),
                pedido.getDireccion(),
                detallesDto
        );
    }
}
