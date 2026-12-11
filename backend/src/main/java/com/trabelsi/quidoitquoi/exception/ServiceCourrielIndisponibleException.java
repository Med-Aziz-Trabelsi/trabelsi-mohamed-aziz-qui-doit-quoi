package com.trabelsi.quidoitquoi.exception;

public class ServiceCourrielIndisponibleException extends RuntimeException {

    public ServiceCourrielIndisponibleException(String message) {
        super(message);
    }

    public ServiceCourrielIndisponibleException(String message, Throwable cause) {
        super(message, cause);
    }
}
