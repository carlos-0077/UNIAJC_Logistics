package com.uniajc.logistics.state;

public class EstadoEnviado implements EstadoPedido {
    public static final String NOMBRE = "Enviado";

    @Override
    public void entregar(ContextoEstado contexto) {
        contexto.transicionarA(new EstadoEntregado());
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }
}
