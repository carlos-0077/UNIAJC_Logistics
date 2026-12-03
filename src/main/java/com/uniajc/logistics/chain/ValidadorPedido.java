package com.uniajc.logistics.chain;

import com.uniajc.logistics.model.Pedido;

public abstract class ValidadorPedido {
    protected ValidadorPedido siguiente;

    public ValidadorPedido encadenarCon(ValidadorPedido siguiente) {
        this.siguiente = siguiente;
        return siguiente;
    }

    public final boolean validar(Pedido pedido) {
        if (!verificar(pedido)) {
            return false;
        }
        return siguiente == null || siguiente.validar(pedido);
    }

    protected abstract boolean verificar(Pedido pedido);
}
