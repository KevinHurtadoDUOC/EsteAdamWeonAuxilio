package cl.duoc.SonidoVivo_BackEnd.dto;

import cl.duoc.SonidoVivo_BackEnd.model.EstadoPedido;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PedidoResponse {
    private Long id;
    private LocalDateTime fecha;
    private EstadoPedido estado;
    private Integer total;
    private Long usuarioId;
    private String nombreCliente;
    private String emailCliente;
    private String direccion;
    private List<DetallePedidoDTO> detalles;
}
