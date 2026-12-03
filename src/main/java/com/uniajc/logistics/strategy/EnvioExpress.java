package com.uniajc.logistics.strategy;

public class EnvioExpress implements EstrategiaEnvio {
    public static final double FACTOR_EXPRESS = 1.8;

    private final double tarifaBase;
    private final double recargoPrioridad;

    public EnvioExpress(double tarifaBase, double recargoPrioridad) {
        this.tarifaBase = tarifaBase;
        this.recargoPrioridad = recargoPrioridad;
    }

    @Override
    public double calcularCosto(DatosEnvio datos) {
        return (tarifaBase * FACTOR_EXPRESS) + recargoPrioridad;
    }

    @Override
    public String obtenerNombre() {
        return "Express";
    }
}
