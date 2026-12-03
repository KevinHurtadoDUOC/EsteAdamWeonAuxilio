package cl.duoc.SonidoVivo_BackEnd.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PedidoRequest {

    private String direccion;

    @NotEmpty(message = "El pedido debe contener al menos un producto.")
    @Valid
    private List<ItemPedidoRequest> items;
}
