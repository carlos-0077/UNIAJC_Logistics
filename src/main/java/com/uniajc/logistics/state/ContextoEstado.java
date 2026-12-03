package com.uniajc.logistics.state;

/**
 * Puerto mínimo que el pedido ofrece a sus estados para solicitar una transición.
 * Evita que los estados dependan de la clase Pedido (rompe el ciclo model <-> state)
 * y que el método de cambio de estado sea público.
 */
public interface ContextoEstado {
    void transicionarA(EstadoPedido nuevoEstado);
}
