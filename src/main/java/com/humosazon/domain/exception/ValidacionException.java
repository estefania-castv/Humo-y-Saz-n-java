package com.humosazon.domain.exception;


public class ValidacionException extends RuntimeException {
    private final String campo;

    public ValidacionException(String campo, String mensaje) {
        super("Campo '" + campo + "': " + mensaje);
        this.campo = campo;
    }

    public String getCampo() { return campo; }
}
