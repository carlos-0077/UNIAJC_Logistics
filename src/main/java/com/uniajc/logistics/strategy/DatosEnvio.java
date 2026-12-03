package com.uniajc.logistics.strategy;

/** Datos de solo lectura que necesita una estrategia; evita depender de Pedido. */
public record DatosEnvio(double pesoKg, String destino) {
}
