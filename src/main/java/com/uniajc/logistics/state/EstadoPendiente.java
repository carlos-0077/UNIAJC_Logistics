package com.uniajc.logistics.state;

public class EstadoPendiente implements EstadoPedido {
    public static final String NOMBRE = "Pendiente";

    @Override
    public void pagar(ContextoEstado contexto) {
        contexto.transicionarA(new EstadoPagado());
    }

    @Override
    public void cancelar(ContextoEstado contexto) {
        contexto.transicionarA(new EstadoCancelado());
    }

    @Override
    public void validarCambioEnvio() {
        // Permitido: el cliente aún no ha pagado.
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
