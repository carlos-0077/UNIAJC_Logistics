package com.uniajc.logistics;

import com.uniajc.logistics.chain.*;
import com.uniajc.logistics.command.*;
import com.uniajc.logistics.core.MotorProcesamientoPedidos;
import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.observer.*;
import com.uniajc.logistics.state.EstadoPagado;
import com.uniajc.logistics.strategy.*;

import java.util.Set;

public class Main {
    public static void main(String[] args) {
        ValidadorPedido cadena = new ValidadorStock(true);
        cadena.encadenarCon(new ValidadorFraude(500_000))
              .encadenarCon(new ValidadorCobertura(Set.of("Cali", "Bogotá", "Medellín")));

        MotorProcesamientoPedidos motor = new MotorProcesamientoPedidos(cadena);

        Pedido pedido = new Pedido(
                "PED-001", "cliente@uniajc.edu.co", true,
                "Cali", "Av. Estación # 10-20", 3.5,
                150_000, new EnvioEstandar(10_000, 2_000)
        );

        ClienteNotificador cliObs = new ClienteNotificador();
        BodegaListener bodObs = new BodegaListener();
        AuditoriaLogger audObs = new AuditoriaLogger();

        pedido.agregarObservador(cliObs);                      // todas las transiciones
        pedido.agregarObservador(EstadoPagado.class, bodObs);  // solo cuando pasa a Pagado
        pedido.agregarObservador(audObs);                      // todas las transiciones

        if (motor.procesarNuevoPedido(pedido)) {
            pedido.setEstrategiaEnvio(new EnvioExpress(10_000, 15_000));
            motor.ejecutarComando(new AplicarDescuentoCommand(pedido, 20_000));
            pedido.pagar();
            pedido.preparar();
            pedido.enviar();
            pedido.entregar();
        } else {
            System.out.println("Pedido rechazado: " + pedido.getMotivoRechazo());
        }

        System.out.println("Estado final: " + pedido.getEstadoActual().getNombre());
        System.out.println("Total: $" + pedido.calcularTotal());
        audObs.getHistorial().forEach(System.out::println);
        bodObs.getOrdenesAlistamiento().forEach(System.out::println);
    }
}
