package com.uniajc.logistics.state;

public class EstadoCancelado implements EstadoPedido {
    public static final String NOMBRE = "Cancelado";

    @Override
    public String getNombre() {
        return NOMBRE;
    }
}
