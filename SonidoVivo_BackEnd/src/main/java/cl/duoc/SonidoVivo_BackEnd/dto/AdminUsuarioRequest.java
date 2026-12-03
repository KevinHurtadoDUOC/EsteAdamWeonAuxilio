package cl.duoc.SonidoVivo_BackEnd.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminUsuarioRequest {

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 100)
    private String nombre;

    @Size(max = 100)
    private String apellido;

    @NotBlank(message = "El correo electrónico es obligatorio.")
    @Email(message = "El formato del correo electrónico no es válido.")
    @Size(max = 150)
    @JsonAlias("correo")
    private String email;

    private String password;

    private LocalDate fechaNacimiento;

    @Size(max = 200)
    private String direccion;

    @Size(max = 100)
    private String region;

    @Size(max = 50)
    private String genero;

    @NotBlank(message = "El rol es obligatorio.")
    private String rol;

    private Boolean activo;
}
