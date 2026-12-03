package com.uniajc.logistics.chain;

import com.uniajc.logistics.model.Pedido;

public class ValidadorStock extends ValidadorPedido {
    private final boolean stockDisponible;

    public ValidadorStock(boolean stockDisponible) {
        this.stockDisponible = stockDisponible;
    }

    @Override
    protected boolean verificar(Pedido pedido) {
        if (!stockDisponible) {
            pedido.setMotivoRechazo("Stock insuficiente para los productos solicitados.");
            return false;
        }
        return true;
    }
}
