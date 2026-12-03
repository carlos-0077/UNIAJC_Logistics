package com.uniajc.logistics.command;

import com.uniajc.logistics.model.Pedido;

public class CambiarDireccionCommand extends ComandoAdministrativo {
    private final String nuevaDireccion;
    private String direccionAnterior;

    public CambiarDireccionCommand(Pedido pedido, String nuevaDireccion) {
        super(pedido);
        this.nuevaDireccion = nuevaDireccion;
    }

    @Override
    protected void aplicar() {
        String previa = pedido.getDireccionEntrega();
        pedido.cambiarDireccion(nuevaDireccion);
        this.direccionAnterior = previa;
    }

    @Override
    protected void revertir() {
        pedido.cambiarDireccion(direccionAnterior);
    }
}
