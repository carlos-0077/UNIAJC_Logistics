package com.uniajc.logistics.observer;

import java.time.LocalDateTime;

public record RegistroAuditoria(LocalDateTime fecha,
                                String idPedido,
                                String estadoAnterior,
                                String estadoNuevo) {
    @Override
    public String toString() {
        return String.format("[%s] Pedido %s | %s -> %s", fecha, idPedido, estadoAnterior, estadoNuevo);
    }
}
