package com.uniajc.logistics.observer;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AuditoriaLogger implements PedidoObserver {
    private final List<RegistroAuditoria> historial = new ArrayList<>();
    private final Clock reloj;

    public AuditoriaLogger() {
        this(Clock.systemDefaultZone());
    }

    /** El reloj es inyectable para poder probar la marca de tiempo. */
    public AuditoriaLogger(Clock reloj) {
        this.reloj = reloj;
    }

    @Override
    public void onCambioEstado(EventoPedido evento) {
        historial.add(new RegistroAuditoria(LocalDateTime.now(reloj), evento.idPedido(),
                evento.estadoAnterior(), evento.estadoNuevo()));
    }

    public List<RegistroAuditoria> getHistorial() {
        return Collections.unmodifiableList(historial);
    }
}
