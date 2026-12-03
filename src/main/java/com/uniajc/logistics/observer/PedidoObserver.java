package com.uniajc.logistics.observer;

@FunctionalInterface
public interface PedidoObserver {
    void onCambioEstado(EventoPedido evento);
}
