package com.uniajc.logistics.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ClienteNotificador implements PedidoObserver {
    private final List<String> mensajesEnviados = new ArrayList<>();

    @Override
    public void onCambioEstado(EventoPedido evento) {
        mensajesEnviados.add(String.format("Notificación a %s: Su pedido %s cambió de [%s] a [%s].",
                evento.clienteEmail(), evento.idPedido(), evento.estadoAnterior(), evento.estadoNuevo()));
    }

    public List<String> getMensajesEnviados() {
        return Collections.unmodifiableList(mensajesEnviados);
    }
}
