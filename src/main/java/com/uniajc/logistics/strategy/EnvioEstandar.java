package com.uniajc.logistics.strategy;

public class EnvioEstandar implements EstrategiaEnvio {
    private final double tarifaBase;
    private final double costoPorKg;

    public EnvioEstandar(double tarifaBase, double costoPorKg) {
        this.tarifaBase = tarifaBase;
        this.costoPorKg = costoPorKg;
    }

    @Override
    public double calcularCosto(DatosEnvio datos) {
        return tarifaBase + (datos.pesoKg() * costoPorKg);
    }

    @Override
    public String obtenerNombre() {
        return "Estándar";
    }
}
