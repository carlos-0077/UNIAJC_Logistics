package com.uniajc.logistics.core;

import com.uniajc.logistics.chain.ValidadorPedido;
import com.uniajc.logistics.command.ComandoPedido;
import com.uniajc.logistics.command.HistorialComandos;
import com.uniajc.logistics.model.Pedido;

import java.util.HashMap;
import java.util.Map;

public class MotorProcesamientoPedidos {
    private final ValidadorPedido cadenaValidacion;
    private final Map<String, HistorialComandos> historiales = new HashMap<>();

    public MotorProcesamientoPedidos(ValidadorPedido cadenaValidacion) {
        this.cadenaValidacion = cadenaValidacion;
    }

    /**
     * Pasa el pedido por la cadena de validación. Un pedido rechazado se cancela, de modo que
     * el propio ciclo de vida (State) impide pagarlo, prepararlo o enviarlo.
     */
    public boolean procesarNuevoPedido(Pedido pedido) {
        pedido.setMotivoRechazo(null);
        boolean aprobado = cadenaValidacion.validar(pedido);
        pedido.setValidado(aprobado);
        if (!aprobado) {
            pedido.cancelar();
        }
        return aprobado;
    }

    public void ejecutarComando(ComandoPedido comando) {
        comando.execute();
        historiales.computeIfAbsent(comando.idPedido(), id -> new HistorialComandos()).registrar(comando);
    }

    /** Deshace el último comando del pedido indicado; devuelve false si no hay nada que deshacer. */
    public boolean deshacerUltimoComando(String idPedido) {
        HistorialComandos historial = historiales.get(idPedido);
        return historial != null && historial.deshacerUltimo();
    }

    public int comandosPendientes(String idPedido) {
        HistorialComandos historial = historiales.get(idPedido);
        return historial == null ? 0 : historial.tamano();
    }
}
