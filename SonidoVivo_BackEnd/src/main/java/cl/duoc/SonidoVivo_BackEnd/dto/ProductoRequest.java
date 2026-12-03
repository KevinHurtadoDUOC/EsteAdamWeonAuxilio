package cl.duoc.SonidoVivo_BackEnd.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductoRequest {

    @NotBlank(message = "El código del producto es obligatorio.")
    @Size(max = 20)
    private String id;

    @NotBlank(message = "El nombre del producto es obligatorio.")
    @Size(max = 100)
    private String nombre;

    @NotBlank(message = "La marca del producto es obligatoria.")
    @Size(max = 50)
    private String marca;

    @NotBlank(message = "El modelo del producto es obligatorio.")
    @Size(max = 50)
    private String modelo;

    @NotNull(message = "El stock es obligatorio.")
    @Min(value = 0, message = "El stock no puede ser negativo.")
    private Integer stock;

    @NotNull(message = "El precio es obligatorio.")
    @Min(value = 1, message = "El precio debe ser mayor a cero.")
    private Integer precio;

    @Size(max = 500)
    private String descripcion;

    private String categoriaNombre;

    private Object categoria;

    public String getCategoriaNombre() {
        if (categoriaNombre != null && !categoriaNombre.isBlank()) {
            return categoriaNombre;
        }
        if (categoria instanceof String texto && !texto.isBlank()) {
            return texto;
        }
        if (categoria instanceof Map<?, ?> mapa) {
            Object nombreCat = mapa.get("nombre");
            if (nombreCat != null) {
                return String.valueOf(nombreCat);
            }
        }
        return "";
    }
}
