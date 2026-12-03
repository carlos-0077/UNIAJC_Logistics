package com.uniajc.logistics;

import com.uniajc.logistics.chain.*;
import com.uniajc.logistics.command.*;
import com.uniajc.logistics.core.MotorProcesamientoPedidos;
import com.uniajc.logistics.exception.OperacionPedidoInvalidaException;
import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.observer.*;
import com.uniajc.logistics.state.EstadoPagado;
import com.uniajc.logistics.strategy.*;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class UniajcLogisticsTest {

    private Pedido crearPedido(String id) {
        return new Pedido(
                id, "usuario@uniajc.edu.co", true,
                "Cali", "Calle 5 # 20-30", 2.0,
                100_000, new EnvioEstandar(10_000, 2_500)
        );
    }

    private Pedido crearPedidoBase() {
        return crearPedido("PED-100");
    }

    private ValidadorPedido cadenaCompleta(double umbralFraude, Set<String> destinos) {
        ValidadorPedido cadena = new ValidadorStock(true);
        cadena.encadenarCon(new ValidadorFraude(umbralFraude))
              .encadenarCon(new ValidadorCobertura(destinos));
        return cadena;
    }

    // ===================== Chain of Responsibility =====================

    @Test
    void test01_PipelineValidacionExitosa() {
        MotorProcesamientoPedidos motor = new MotorProcesamientoPedidos(
                cadenaCompleta(500_000, Set.of("Cali", "Jamundí")));
        Pedido pedido = crearPedidoBase();

        assertTrue(motor.procesarNuevoPedido(pedido));
        assertTrue(pedido.isValidado());
        assertNull(pedido.getMotivoRechazo());
        assertEquals("Pendiente", pedido.getEstadoActual().getNombre());
    }

    @Test
    void test02_RechazoEnCadenaPorFraudeDetieneFlujo() {
        AtomicInteger llamadasEslabonPosterior = new AtomicInteger();
        ValidadorPedido eslabonPosterior = new ValidadorPedido() {
            @Override
            protected boolean verificar(Pedido pedido) {
                llamadasEslabonPosterior.incrementAndGet();
                return true;
            }
        };
        ValidadorPedido cadena = new ValidadorStock(true);
        cadena.encadenarCon(new ValidadorFraude(50_000)).encadenarCon(eslabonPosterior);

        MotorProcesamientoPedidos motor = new MotorProcesamientoPedidos(cadena);
        Pedido pedidoSospechoso = new Pedido(
                "PED-101", "nuevo@correo.com", false,
                "Cali", "Cra 1 # 1-01", 1.0,
                200_000, new EnvioEstandar(10_000, 2_000)
        );

        assertFalse(motor.procesarNuevoPedido(pedidoSospechoso));
        assertTrue(pedidoSospechoso.getMotivoRechazo().contains("fraude"));
        assertEquals(0, llamadasEslabonPosterior.get(), "La cadena debe detenerse en el primer rechazo");
    }

    @Test
    void test03_RechazoEnCadenaPorCobertura() {
        MotorProcesamientoPedidos motor = new MotorProcesamientoPedidos(
                cadenaCompleta(500_000, Set.of("Cali", "Bogotá")));
        Pedido pedidoSinRuta = new Pedido(
                "PED-102", "user@correo.com", true,
                "Leticia", "Centro", 1.0,
                80_000, new EnvioEstandar(10_000, 2_000)
        );

        assertFalse(motor.procesarNuevoPedido(pedidoSinRuta));
        assertTrue(pedidoSinRuta.getMotivoRechazo().contains("Leticia"));
    }

    @Test
    void test04_RechazoPorStockInsuficiente() {
        ValidadorPedido cadena = new ValidadorStock(false);
        cadena.encadenarCon(new ValidadorFraude(500_000));
        MotorProcesamientoPedidos motor = new MotorProcesamientoPedidos(cadena);
        Pedido pedido = crearPedidoBase();

        assertFalse(motor.procesarNuevoPedido(pedido));
        assertTrue(pedido.getMotivoRechazo().contains("Stock"));
    }

    @Test
    void test05_PedidoRechazadoQuedaCanceladoYNoPuedePagarse() {
        MotorProcesamientoPedidos motor = new MotorProcesamientoPedidos(
                cadenaCompleta(500_000, Set.of("Bogotá")));
        Pedido pedido = crearPedidoBase(); // destino Cali: sin cobertura

        assertFalse(motor.procesarNuevoPedido(pedido));
        assertEquals("Cancelado", pedido.getEstadoActual().getNombre());
        assertThrows(OperacionPedidoInvalidaException.class, pedido::pagar);
    }

    // ===================== State =====================

    @Test
    void test06_TransicionProhibidaPrepararSinPagar() {
        Pedido pedido = crearPedidoBase();
        assertThrows(OperacionPedidoInvalidaException.class, pedido::preparar);
        assertEquals("Pendiente", pedido.getEstadoActual().getNombre());
    }

    @Test
    void test07_CancelacionProhibidaDespuesDeEnviado() {
        Pedido pedido = crearPedidoBase();
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();

        assertThrows(OperacionPedidoInvalidaException.class, pedido::cancelar);
        assertEquals("Enviado", pedido.getEstadoActual().getNombre());
    }

    @Test
    void test08_EstadoEntregadoEsTerminal() {
        Pedido pedido = crearPedidoBase();
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        pedido.entregar();

        assertEquals("Entregado", pedido.getEstadoActual().getNombre());
        assertThrows(OperacionPedidoInvalidaException.class, pedido::cancelar);
        assertThrows(OperacionPedidoInvalidaException.class, pedido::pagar);
        assertThrows(OperacionPedidoInvalidaException.class, pedido::preparar);
        assertThrows(OperacionPedidoInvalidaException.class, pedido::enviar);
    }

    @Test
    void test09_CancelacionPermitidaDesdePendiente() {
        Pedido pedido = crearPedidoBase();
        pedido.cancelar();
        assertEquals("Cancelado", pedido.getEstadoActual().getNombre());
    }

    @Test
    void test10_CancelacionPermitidaDesdePagado() {
        Pedido pedido = crearPedidoBase();
        pedido.pagar();
        pedido.cancelar();
        assertEquals("Cancelado", pedido.getEstadoActual().getNombre());
    }

    @Test
    void test11_CancelacionPermitidaDesdeEnPreparacion() {
        Pedido pedido = crearPedidoBase();
        pedido.pagar();
        pedido.preparar();
        pedido.cancelar();
        assertEquals("Cancelado", pedido.getEstadoActual().getNombre());
    }

    // ===================== Strategy =====================

    @Test
    void test12_CambioDinamicoEstrategiasYCumplimientoOCP() {
        Pedido pedido = crearPedidoBase();
        // Estándar: 10000 + 2.0 * 2500 = 15000 -> Total 115000
        assertEquals(115_000, pedido.calcularTotal(), 0.01);

        // Cambio en tiempo de ejecución a Express: (10000 * 1.8) + 12000 = 30000 -> Total 130000
        pedido.setEstrategiaEnvio(new EnvioExpress(10_000, 12_000));
        assertEquals(130_000, pedido.calcularTotal(), 0.01);

        // Cumplimiento OCP: nueva estrategia sin modificar ninguna clase existente
        EstrategiaEnvio retiroEnPunto = new EstrategiaEnvio() {
            @Override
            public double calcularCosto(DatosEnvio datos) { return 0.0; }
            @Override
            public String obtenerNombre() { return "Retiro en Punto"; }
        };
        pedido.setEstrategiaEnvio(retiroEnPunto);
        assertEquals(100_000, pedido.calcularTotal(), 0.01);
    }

    @Test
    void test13_EnvioInternacionalUsaTarifaPorZonaMasRecargo() {
        Pedido pedido = crearPedidoBase();
        pedido.setEstrategiaEnvio(new EnvioInternacional(ZonaGeografica.EUROPA, 25_000));
        // 100000 + 90000 (zona) + 25000 (arancel)
        assertEquals(215_000, pedido.calcularTotal(), 0.01);
    }

    @Test
    void test14_NoSePuedeCambiarEstrategiaDespuesDePagar() {
        Pedido pedido = crearPedidoBase();
        pedido.pagar();
        assertThrows(OperacionPedidoInvalidaException.class,
                () -> pedido.setEstrategiaEnvio(new EnvioExpress(10_000, 12_000)));
        assertEquals(115_000, pedido.calcularTotal(), 0.01);
    }

    // ===================== Observer =====================

    @Test
    void test15_ObservadoresNotificadosBodegaSoloEnPagado() {
        Pedido pedido = crearPedidoBase();
        ClienteNotificador clienteObs = new ClienteNotificador();
        BodegaListener bodegaObs = new BodegaListener();
        AuditoriaLogger auditoriaObs = new AuditoriaLogger();

        pedido.agregarObservador(clienteObs);
        pedido.agregarObservador(EstadoPagado.class, bodegaObs);
        pedido.agregarObservador(auditoriaObs);

        pedido.pagar();
        pedido.preparar();

        assertEquals(2, clienteObs.getMensajesEnviados().size());
        assertEquals(1, bodegaObs.getOrdenesAlistamiento().size());
        assertEquals(2, auditoriaObs.getHistorial().size());
    }

    @Test
    void test16_TransicionFallidaNoNotificaObservadores() {
        Pedido pedido = crearPedidoBase();
        ClienteNotificador clienteObs = new ClienteNotificador();
        pedido.agregarObservador(clienteObs);

        assertThrows(OperacionPedidoInvalidaException.class, pedido::preparar);

        assertTrue(clienteObs.getMensajesEnviados().isEmpty());
    }

    @Test
    void test17_AuditoriaRegistraMarcaDeTiempoEstadoAnteriorYNuevo() {
        Clock relojFijo = Clock.fixed(Instant.parse("2026-12-02T10:00:00Z"), ZoneOffset.UTC);
        AuditoriaLogger auditoria = new AuditoriaLogger(relojFijo);
        Pedido pedido = crearPedidoBase();
        pedido.agregarObservador(auditoria);

        pedido.pagar();

        RegistroAuditoria registro = auditoria.getHistorial().get(0);
        assertEquals(LocalDateTime.of(2026, 12, 2, 10, 0), registro.fecha());
        assertEquals("PED-100", registro.idPedido());
        assertEquals("Pendiente", registro.estadoAnterior());
        assertEquals("Pagado", registro.estadoNuevo());
    }

    @Test
    void test18_ObservadorRemovidoYaNoRecibeEventos() {
        Pedido pedido = crearPedidoBase();
        ClienteNotificador clienteObs = new ClienteNotificador();
        pedido.agregarObservador(clienteObs);

        pedido.pagar();
        pedido.quitarObservador(clienteObs);
        pedido.preparar();

        assertEquals(1, clienteObs.getMensajesEnviados().size());
    }

    @Test
    void test19_ObservadorDefectuosoNoImpideNotificarALosDemas() {
        Pedido pedido = crearPedidoBase();
        ClienteNotificador clienteObs = new ClienteNotificador();
        pedido.agregarObservador(evento -> { throw new IllegalStateException("fallo simulado"); });
        pedido.agregarObservador(clienteObs);

        pedido.pagar();

        assertEquals("Pagado", pedido.getEstadoActual().getNombre());
        assertEquals(1, clienteObs.getMensajesEnviados().size());
    }

    // ===================== Command =====================

    @Test
    void test20_CommandExecuteYUndoAntesDeEnviar() {
        MotorProcesamientoPedidos motor = new MotorProcesamientoPedidos(new ValidadorStock(true));
        Pedido pedido = crearPedidoBase();

        motor.ejecutarComando(new CambiarDireccionCommand(pedido, "Nueva Dirección # 99"));
        assertEquals("Nueva Dirección # 99", pedido.getDireccionEntrega());

        assertTrue(motor.deshacerUltimoComando(pedido.getId()));
        assertEquals("Calle 5 # 20-30", pedido.getDireccionEntrega());

        pedido.pagar();
        pedido.preparar();
        pedido.enviar();

        assertThrows(OperacionPedidoInvalidaException.class,
                () -> motor.ejecutarComando(new AplicarDescuentoCommand(pedido, 10_000)));
    }

    @Test
    void test21_AplicarDescuentoYUndoRestauraElTotal() {
        MotorProcesamientoPedidos motor = new MotorProcesamientoPedidos(new ValidadorStock(true));
        Pedido pedido = crearPedidoBase();

        motor.ejecutarComando(new AplicarDescuentoCommand(pedido, 20_000));
        assertEquals(95_000, pedido.calcularTotal(), 0.01);

        motor.deshacerUltimoComando(pedido.getId());
        assertEquals(115_000, pedido.calcularTotal(), 0.01);
    }

    @Test
    void test22_UndoDespuesDeEnviadoFallaYConservaElComandoEnElHistorial() {
        MotorProcesamientoPedidos motor = new MotorProcesamientoPedidos(new ValidadorStock(true));
        Pedido pedido = crearPedidoBase();
        motor.ejecutarComando(new CambiarDireccionCommand(pedido, "Otra dirección"));
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();

        assertThrows(OperacionPedidoInvalidaException.class,
                () -> motor.deshacerUltimoComando(pedido.getId()));
        assertEquals(1, motor.comandosPendientes(pedido.getId()));
        assertEquals("Otra dirección", pedido.getDireccionEntrega());
    }

    @Test
    void test23_UndoSinExecuteLanzaExcepcionYNoCorrompeElPedido() {
        Pedido pedido = crearPedidoBase();
        ComandoPedido comando = new CambiarDireccionCommand(pedido, "Otra dirección");

        assertThrows(OperacionPedidoInvalidaException.class, comando::undo);
        assertEquals("Calle 5 # 20-30", pedido.getDireccionEntrega());
    }

    @Test
    void test24_DescuentoInvalidoEsRechazado() {
        Pedido pedido = crearPedidoBase();
        assertThrows(OperacionPedidoInvalidaException.class,
                () -> new AplicarDescuentoCommand(pedido, -1).execute());
        assertThrows(OperacionPedidoInvalidaException.class,
                () -> new AplicarDescuentoCommand(pedido, 100_001).execute());
        assertEquals(0.0, pedido.getDescuentoAplicado(), 0.0);
    }

    @Test
    void test25_HistorialDeComandosEsIndependientePorPedido() {
        MotorProcesamientoPedidos motor = new MotorProcesamientoPedidos(new ValidadorStock(true));
        Pedido pedidoA = crearPedido("PED-A");
        Pedido pedidoB = crearPedido("PED-B");

        motor.ejecutarComando(new CambiarDireccionCommand(pedidoA, "Dirección A2"));

        assertFalse(motor.deshacerUltimoComando(pedidoB.getId()));
        assertEquals("Dirección A2", pedidoA.getDireccionEntrega());
        assertTrue(motor.deshacerUltimoComando(pedidoA.getId()));
        assertEquals("Calle 5 # 20-30", pedidoA.getDireccionEntrega());
    }
}
