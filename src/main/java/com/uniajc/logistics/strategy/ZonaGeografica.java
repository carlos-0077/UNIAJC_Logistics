package com.uniajc.logistics.strategy;

public enum ZonaGeografica {
    AMERICA_LATINA(40_000),
    NORTEAMERICA(60_000),
    EUROPA(90_000),
    ASIA(120_000);

    private final double tarifa;

    ZonaGeografica(double tarifa) {
        this.tarifa = tarifa;
    }

    public double getTarifa() {
        return tarifa;
    }
}
