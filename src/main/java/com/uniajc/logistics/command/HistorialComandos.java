package com.uniajc.logistics.command;

import java.util.ArrayDeque;
import java.util.Deque;

/** Pila de comandos ejecutados de UN pedido. */
public class HistorialComandos {
    private final Deque<ComandoPedido> pila = new ArrayDeque<>();

    public void registrar(ComandoPedido comando) {
        pila.push(comando);
    }

    /**
     * Deshace el último comando. Si el undo falla (p. ej. el pedido ya fue enviado) el comando
     * permanece en el historial: solo se retira cuando el undo termina bien.
     */
    public boolean deshacerUltimo() {
        ComandoPedido ultimo = pila.peek();
        if (ultimo == null) {
            return false;
        }
        ultimo.undo();
        pila.pop();
        return true;
    }

    public int tamano() {
        return pila.size();
    }
}
