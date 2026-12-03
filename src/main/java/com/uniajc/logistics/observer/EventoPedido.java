package com.uniajc.logistics.observer;

/** Evento inmutable emitido en cada transición exitosa de estado. */
public record EventoPedido(String idPedido,
                           String clienteEmail,
                           String direccionEntrega,
                           String estadoAnterior,
                           String estadoNuevo) {
}
