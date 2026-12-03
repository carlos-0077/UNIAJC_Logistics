package com.uniajc.logistics.chain;

import com.uniajc.logistics.model.Pedido;

public class ValidadorFraude extends ValidadorPedido {
    private final double umbralSospechoso;

    public ValidadorFraude(double umbralSospechoso) {
        this.umbralSospechoso = umbralSospechoso;
    }

    @Override
    protected boolean verificar(Pedido pedido) {
        if (!pedido.isClienteConHistorial() && pedido.calcularTotal() > umbralSospechoso) {
            pedido.setMotivoRechazo("Alerta de fraude: monto supera umbral permitido para cliente sin historial.");
            return false;
        }
        return true;
    }
}
