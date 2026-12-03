package com.uniajc.logistics.command;

import com.uniajc.logistics.exception.OperacionPedidoInvalidaException;
import com.uniajc.logistics.model.Pedido;

import java.util.Objects;

/**
 * Plantilla común: controla que un comando no se ejecute dos veces ni se deshaga
 * sin haberse ejecutado. La validación de estado la hace el propio Pedido.
 */
public abstract class ComandoAdministrativo implements ComandoPedido {
    protected final Pedido pedido;
    private boolean ejecutado;

    protected ComandoAdministrativo(Pedido pedido) {
        this.pedido = Objects.requireNonNull(pedido);
    }

    @Override
    public final void execute() {
        if (ejecutado) {
            throw new OperacionPedidoInvalidaException("El comando ya fue ejecutado.");
        }
        aplicar();
        ejecutado = true;
    }

    @Override
    public final void undo() {
        if (!ejecutado) {
            throw new OperacionPedidoInvalidaException("No se puede deshacer un comando que no se ha ejecutado.");
        }
        revertir();
        ejecutado = false;
    }

    @Override
    public String idPedido() {
        return pedido.getId();
    }

    protected abstract void aplicar();

    protected abstract void revertir();
}
