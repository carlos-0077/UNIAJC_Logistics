package com.uniajc.logistics.state;

public class EstadoPagado implements EstadoPedido {
    public static final String NOMBRE = "Pagado";

    @Override
    public void preparar(ContextoEstado contexto) {
        contexto.transicionarA(new EstadoEnPreparacion());
    }

    @Override
    public void cancelar(ContextoEstado contexto) {
        contexto.transicionarA(new EstadoCancelado());
    }

    @Override
    public void validarModificacionAdministrativa(String operacion) {
        // Permitido: el pedido no ha sido enviado.
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }
}
