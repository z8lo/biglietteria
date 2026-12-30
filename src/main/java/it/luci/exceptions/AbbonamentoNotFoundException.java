package it.luci.exceptions;

public class AbbonamentoNotFoundException extends Exception {
    public AbbonamentoNotFoundException(String message) {
        super(message);
    }
    public AbbonamentoNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
