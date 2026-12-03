package com.uniajc.logistics.observer;

import com.uniajc.logistics.state.EstadoPedido;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Sujeto del patrón Observer. Permite suscribirse a todas las transiciones o solo a las que
 * llegan a un estado concreto, sin ningún condicional: el filtrado es una búsqueda en el mapa.
 */
public class PublicadorEventos {
    private final List<PedidoObserver> globales = new ArrayList<>();
    private final Map<Class<? extends EstadoPedido>, List<PedidoObserver>> porEstado = new HashMap<>();

    public void suscribir(PedidoObserver observador) {
        globales.add(Objects.requireNonNull(observador));
    }

    public void suscribir(Class<? extends EstadoPedido> estadoNuevo, PedidoObserver observador) {
        Objects.requireNonNull(observador);
        porEstado.computeIfAbsent(estadoNuevo, clave -> new ArrayList<>()).add(observador);
    }

    public void cancelarSuscripcion(PedidoObserver observador) {
        globales.remove(observador);
        porEstado.values().forEach(lista -> lista.remove(observador));
    }

    public void publicar(Class<? extends EstadoPedido> estadoNuevo, EventoPedido evento) {
        List<PedidoObserver> destinatarios = new ArrayList<>(globales);
        destinatarios.addAll(porEstado.getOrDefault(estadoNuevo, List.of()));
        for (PedidoObserver observador : destinatarios) {
            notificarAislando(observador, evento);
        }
    }

    /** Un suscriptor defectuoso no debe impedir que los demás reciban el evento. */
    private void notificarAislando(PedidoObserver observador, EventoPedido evento) {
        try {
            observador.onCambioEstado(evento);
        } catch (RuntimeException e) {
            System.err.println("Observador " + observador.getClass().getSimpleName()
                    + " falló al procesar el evento del pedido " + evento.idPedido() + ": " + e);
        }
    }
}
