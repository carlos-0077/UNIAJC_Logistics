package com.uniajc.logistics.exception;

public class OperacionPedidoInvalidaException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public OperacionPedidoInvalidaException(String mensaje) {
        super(mensaje);
    }
}
