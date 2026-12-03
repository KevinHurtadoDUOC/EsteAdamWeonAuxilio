package cl.duoc.SonidoVivo_BackEnd.service;

import cl.duoc.SonidoVivo_BackEnd.dto.ProductoMasVendidoDTO;
import cl.duoc.SonidoVivo_BackEnd.dto.ReporteResponse;
import cl.duoc.SonidoVivo_BackEnd.model.DetallePedido;
import cl.duoc.SonidoVivo_BackEnd.model.EstadoPedido;
import cl.duoc.SonidoVivo_BackEnd.model.Pedido;
import cl.duoc.SonidoVivo_BackEnd.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ReporteService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Transactional(readOnly = true)
    public ReporteResponse generarReporte(String periodoParam) {
        String periodo = (periodoParam == null || periodoParam.isBlank())
                ? "SEMANA"
                : periodoParam.trim().toUpperCase(Locale.ROOT);

        LocalDate hoy = LocalDate.now();
        LocalDateTime desde = switch (periodo) {
            case "SEMANA" -> hoy.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay();
            case "MES" -> hoy.withDayOfMonth(1).atStartOfDay();
            case "ANIO" -> hoy.withDayOfYear(1).atStartOfDay();
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Período no válido. Usa SEMANA, MES o ANIO."
            );
        };

        List<Pedido> pedidos = pedidoRepository
                .findByFechaGreaterThanEqualAndEstadoNotOrderByFechaDesc(desde, EstadoPedido.CANCELADA);

        long totalOperaciones = pedidos.size();
        long totalVendido = 0L;
        long productosVendidos = 0L;

        Map<String, AcumuladoProducto> acumulado = new HashMap<>();

        for (Pedido pedido : pedidos) {
            totalVendido += pedido.getTotal();
            for (DetallePedido detalle : pedido.getDetalles()) {
                productosVendidos += detalle.getCantidad();
                acumulado.compute(detalle.getProductoIdSnapshot(), (id, actual) -> {
                    if (actual == null) {
                        return new AcumuladoProducto(id, detalle.getNombreProducto(), detalle.getCantidad());
                    }
                    actual.cantidadVendida += detalle.getCantidad();
                    return actual;
                });
            }
        }

        List<ProductoMasVendidoDTO> topProductos = acumulado.values().stream()
                .sorted(Comparator.comparingLong((AcumuladoProducto a) -> a.cantidadVendida).reversed())
                .limit(5)
                .map(a -> new ProductoMasVendidoDTO(a.productoId, a.nombre, a.cantidadVendida))
                .toList();

        return new ReporteResponse(
                periodo,
                totalOperaciones,
                totalVendido,
                productosVendidos,
                topProductos
        );
    }

    private static final class AcumuladoProducto {
        final String productoId;
        final String nombre;
        long cantidadVendida;

        AcumuladoProducto(String productoId, String nombre, long cantidadVendida) {
            this.productoId = productoId;
            this.nombre = nombre;
            this.cantidadVendida = cantidadVendida;
        }
    }
}
