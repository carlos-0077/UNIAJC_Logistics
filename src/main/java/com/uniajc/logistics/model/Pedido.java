package com.uniajc.logistics.model;

import com.uniajc.logistics.exception.OperacionPedidoInvalidaException;
import com.uniajc.logistics.observer.EventoPedido;
import com.uniajc.logistics.observer.PedidoObserver;
import com.uniajc.logistics.observer.PublicadorEventos;
import com.uniajc.logistics.state.ContextoEstado;
import com.uniajc.logistics.state.EstadoPedido;
import com.uniajc.logistics.state.EstadoPendiente;
import com.uniajc.logistics.strategy.DatosEnvio;
import com.uniajc.logistics.strategy.EstrategiaEnvio;

import java.util.Objects;

public class Pedido {
    private final String id;
    private final String clienteEmail;
    private final boolean clienteConHistorial;
    private final String destino;
    private String direccionEntrega;
    private final double pesoKg;
    private final double subtotalProductos;
    private double descuentoAplicado;
    private EstadoPedido estadoActual;
    private EstrategiaEnvio estrategiaEnvio;
    private final PublicadorEventos publicador = new PublicadorEventos();
    // Referencia privada a cambiarEstado: los estados piden transiciones sin poder invocarlo desde fuera.
    private final ContextoEstado contexto = this::cambiarEstado;
    private String motivoRechazo;
    private boolean validado;

    public Pedido(String id, String clienteEmail, boolean clienteConHistorial,
                  String destino, String direccionEntrega, double pesoKg,
                  double subtotalProductos, EstrategiaEnvio estrategiaEnvio) {
        this.id = id;
        this.clienteEmail = clienteEmail;
        this.clienteConHistorial = clienteConHistorial;
        this.destino = destino;
        this.direccionEntrega = direccionEntrega;
        this.pesoKg = pesoKg;
        this.subtotalProductos = subtotalProductos;
        this.estrategiaEnvio = Objects.requireNonNull(estrategiaEnvio);
        this.estadoActual = new EstadoPendiente();
    }

    // ---- Observer ----

    /** Suscribe un observador a todas las transiciones de estado. */
    public void agregarObservador(PedidoObserver observador) {
        publicador.suscribir(observador);
    }

    /** Suscribe un observador solo a las transiciones que llegan al estado indicado. */
    public void agregarObservador(Class<? extends EstadoPedido> estadoNuevo, PedidoObserver observador) {
        publicador.suscribir(estadoNuevo, observador);
    }

    public void quitarObservador(PedidoObserver observador) {
        publicador.cancelarSuscripcion(observador);
    }

    // ---- State ----

    private void cambiarEstado(EstadoPedido nuevoEstado) {
        String estadoAnterior = this.estadoActual.getNombre();
        this.estadoActual = nuevoEstado;
        publicador.publicar(nuevoEstado.getClass(),
                new EventoPedido(id, clienteEmail, direccionEntrega, estadoAnterior, nuevoEstado.getNombre()));
    }

    public void pagar() {
        estadoActual.pagar(contexto);
    }

    public void preparar() {
        estadoActual.preparar(contexto);
    }

    public void enviar() {
        estadoActual.enviar(contexto);
    }

    public void entregar() {
        estadoActual.entregar(contexto);
    }

    public void cancelar() {
        estadoActual.cancelar(contexto);
    }

    // ---- Strategy ----

    public void setEstrategiaEnvio(EstrategiaEnvio estrategiaEnvio) {
        estadoActual.validarCambioEnvio();
        this.estrategiaEnvio = Objects.requireNonNull(estrategiaEnvio);
    }

    public double calcularCostoEnvio() {
        return estrategiaEnvio.calcularCosto(new DatosEnvio(pesoKg, destino));
    }

    public double calcularTotal() {
        return (subtotalProductos - descuentoAplicado) + calcularCostoEnvio();
    }

    // ---- Operaciones administrativas (las usan los Command) ----

    public void cambiarDireccion(String nuevaDireccion) {
        estadoActual.validarModificacionAdministrativa("cambiar la dirección de entrega");
        this.direccionEntrega = Objects.requireNonNull(nuevaDireccion);
    }

    public void aplicarDescuento(double monto) {
        estadoActual.validarModificacionAdministrativa("modificar el descuento");
        if (monto < 0 || monto > subtotalProductos) {
            throw new OperacionPedidoInvalidaException(
                    "Descuento inválido: debe estar entre 0 y el subtotal (" + subtotalProductos + ").");
        }
        this.descuentoAplicado = monto;
    }

    // ---- Consultas ----

    public String getId() { return id; }
    public String getClienteEmail() { return clienteEmail; }
    public boolean isClienteConHistorial() { return clienteConHistorial; }
    public String getDestino() { return destino; }
    public String getDireccionEntrega() { return direccionEntrega; }
    public double getPesoKg() { return pesoKg; }
    public double getSubtotalProductos() { return subtotalProductos; }
    public double getDescuentoAplicado() { return descuentoAplicado; }
    public EstadoPedido getEstadoActual() { return estadoActual; }
    public EstrategiaEnvio getEstrategiaEnvio() { return estrategiaEnvio; }
    public String getMotivoRechazo() { return motivoRechazo; }
    public void setMotivoRechazo(String motivoRechazo) { this.motivoRechazo = motivoRechazo; }
    public boolean isValidado() { return validado; }
    public void setValidado(boolean validado) { this.validado = validado; }
}
