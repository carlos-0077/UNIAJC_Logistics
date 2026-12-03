package com.uniajc.logistics.command;

import com.uniajc.logistics.model.Pedido;

public class AplicarDescuentoCommand extends ComandoAdministrativo {
    private final double montoDescuento;
    private double descuentoAnterior;

    public AplicarDescuentoCommand(Pedido pedido, double montoDescuento) {
        super(pedido);
        this.montoDescuento = montoDescuento;
    }

    @Override
    protected void aplicar() {
        double previo = pedido.getDescuentoAplicado();
        pedido.aplicarDescuento(montoDescuento);
        this.descuentoAnterior = previo;
    }

    @Override
    protected void revertir() {
        pedido.aplicarDescuento(descuentoAnterior);
    }
}
