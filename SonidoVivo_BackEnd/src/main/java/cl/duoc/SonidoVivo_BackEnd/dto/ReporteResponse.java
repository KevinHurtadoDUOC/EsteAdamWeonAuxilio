package cl.duoc.SonidoVivo_BackEnd.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReporteResponse {
    private String periodo;
    private Long totalOperaciones;
    private Long totalVendido;
    private Long productosVendidos;
    private List<ProductoMasVendidoDTO> productosMasVendidos;
}
