package com.uniajc.logistics.command;

public interface ComandoPedido {
    void execute();

    void undo();

    /** Identifica el pedido afectado, para llevar un historial independiente por pedido. */
    String idPedido();
}
