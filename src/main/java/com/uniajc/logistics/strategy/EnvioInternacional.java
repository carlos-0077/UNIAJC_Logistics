package com.uniajc.logistics.strategy;

import java.util.Objects;

public class EnvioInternacional implements EstrategiaEnvio {
    private final ZonaGeografica zona;
    private final double recargoArancelario;

    public EnvioInternacional(ZonaGeografica zona, double recargoArancelario) {
        this.zona = Objects.requireNonNull(zona);
        this.recargoArancelario = recargoArancelario;
    }

    @Override
    public double calcularCosto(DatosEnvio datos) {
        return zona.getTarifa() + recargoArancelario;
    }

    @Override
    public String obtenerNombre() {
        return "Internacional (" + zona + ")";
    }
}
