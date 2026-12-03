package com.uniajc.logistics.chain;

import com.uniajc.logistics.model.Pedido;
import java.util.Set;

public class ValidadorCobertura extends ValidadorPedido {
    private final Set<String> destinosConCobertura;

    public ValidadorCobertura(Set<String> destinosConCobertura) {
        this.destinosConCobertura = destinosConCobertura;
    }

    @Override
    protected boolean verificar(Pedido pedido) {
        if (!destinosConCobertura.contains(pedido.getDestino())) {
            pedido.setMotivoRechazo("Sin cobertura logística hacia el destino: " + pedido.getDestino());
            return false;
        }
        return true;
    }
}
