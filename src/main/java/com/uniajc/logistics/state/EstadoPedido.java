package com.uniajc.logistics.state;

import com.uniajc.logistics.exception.OperacionPedidoInvalidaException;

public interface EstadoPedido {

    default void pagar(ContextoEstado contexto) {
        throw new OperacionPedidoInvalidaException(
                "No se puede pagar un pedido en estado " + getNombre());
    }

    default void preparar(ContextoEstado contexto) {
        throw new OperacionPedidoInvalidaException(
                "No se puede pasar a EnPreparacion desde estado " + getNombre());
    }

    default void enviar(ContextoEstado contexto) {
        throw new OperacionPedidoInvalidaException(
                "No se puede enviar un pedido desde estado " + getNombre());
    }

    default void entregar(ContextoEstado contexto) {
        throw new OperacionPedidoInvalidaException(
                "No se puede entregar un pedido desde estado " + getNombre());
    }

    default void cancelar(ContextoEstado contexto) {
        throw new OperacionPedidoInvalidaException(
                "No se puede cancelar un pedido en estado " + getNombre());
    }

    /** Lanza excepción de dominio salvo que el estado permita cambiar la modalidad de envío. */
    default void validarCambioEnvio() {
        throw new OperacionPedidoInvalidaException(
                "Solo se puede cambiar la modalidad de envío antes de pagar (estado actual: "
                        + getNombre() + ").");
    }

    /** Lanza excepción de dominio salvo que el estado permita operaciones administrativas. */
    default void validarModificacionAdministrativa(String operacion) {
        throw new OperacionPedidoInvalidaException(
                "No se permite " + operacion + " en estado " + getNombre());
    }

    String getNombre();
}
