package cl.duoc.SonidoVivo_BackEnd.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CambiarEstadoPedidoDTO {

    @NotBlank(message = "El estado es obligatorio.")
    private String estado;
}
