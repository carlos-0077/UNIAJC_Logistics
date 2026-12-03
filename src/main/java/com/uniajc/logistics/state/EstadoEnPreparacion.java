package com.uniajc.logistics.state;

public class EstadoEnPreparacion implements EstadoPedido {
    public static final String NOMBRE = "EnPreparacion";

    @Override
    public void enviar(ContextoEstado contexto) {
        contexto.transicionarA(new EstadoEnviado());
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
