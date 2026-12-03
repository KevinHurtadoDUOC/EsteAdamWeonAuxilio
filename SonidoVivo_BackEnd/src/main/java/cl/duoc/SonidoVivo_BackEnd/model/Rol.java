package cl.duoc.SonidoVivo_BackEnd.model;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public enum Rol {
    CLIENTE,
    VENDEDOR,
    ADMINISTRADOR;

    public static Rol fromString(String rol) {
        if (rol == null || rol.isBlank()) {
            return CLIENTE;
        }
        String normalizado = rol.trim().toUpperCase();
        if ("ADMIN".equals(normalizado)) {
            return ADMINISTRADOR;
        }
        try {
            return Rol.valueOf(normalizado);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Rol no válido: " + rol
            );
        }
    }
}
