package com.uniajc.logistics.state;

public class EstadoEntregado implements EstadoPedido {
    public static final String NOMBRE = "Entregado";

    @Override
    public String getNombre() {
        return NOMBRE;
    }
}
