package com.uniajc.logistics.strategy;

public interface EstrategiaEnvio {
    double calcularCosto(DatosEnvio datos);

    String obtenerNombre();
}
