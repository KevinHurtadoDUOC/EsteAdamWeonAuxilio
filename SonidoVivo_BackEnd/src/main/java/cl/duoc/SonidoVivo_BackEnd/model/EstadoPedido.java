package cl.duoc.SonidoVivo_BackEnd.model;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Set;

public enum EstadoPedido {
    PENDIENTE,
    CONFIRMADA,
    PREPARANDO,
    ENVIADA,
    ENTREGADA,
    CANCELADA;

    private static final Map<EstadoPedido, Set<EstadoPedido>> TRANSICIONES_VALIDAS = Map.of(
            PENDIENTE, Set.of(CONFIRMADA, PREPARANDO, CANCELADA),
            CONFIRMADA, Set.of(PREPARANDO, CANCELADA),
            PREPARANDO, Set.of(ENVIADA, CANCELADA),
            ENVIADA, Set.of(ENTREGADA),
            ENTREGADA, Set.of(),
            CANCELADA, Set.of()
    );

    public boolean puedeTransicionarA(EstadoPedido destino) {
        return TRANSICIONES_VALIDAS.getOrDefault(this, Set.of()).contains(destino);
    }

    public static EstadoPedido fromString(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado del pedido es obligatorio.");
        }
        String normalizado = estado.trim().toUpperCase();
        return switch (normalizado) {
            case "CONFIRMADO" -> CONFIRMADA;
            case "ENVIADO" -> ENVIADA;
            case "ENTREGADO" -> ENTREGADA;
            case "CANCELADO" -> CANCELADA;
            default -> {
                try {
                    yield EstadoPedido.valueOf(normalizado);
                } catch (IllegalArgumentException e) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Estado de pedido no válido: " + estado
                    );
                }
            }
        };
    }
}
