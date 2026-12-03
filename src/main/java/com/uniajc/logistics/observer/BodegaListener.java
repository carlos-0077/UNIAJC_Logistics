package com.uniajc.logistics.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Genera la orden de alistamiento. Se suscribe únicamente a las transiciones hacia
 * {@code EstadoPagado} (ver {@code Pedido.agregarObservador(Class, PedidoObserver)}),
 * por lo que no necesita ningún condicional sobre el estado.
 */
public class BodegaListener implements PedidoObserver {
    private final List<String> ordenesAlistamiento = new ArrayList<>();

    @Override
    public void onCambioEstado(EventoPedido evento) {
        ordenesAlistamiento.add(String.format("ORDEN_ALISTAMIENTO para pedido %s -> Destino: %s",
                evento.idPedido(), evento.direccionEntrega()));
    }

    public List<String> getOrdenesAlistamiento() {
        return Collections.unmodifiableList(ordenesAlistamiento);
    }
}
