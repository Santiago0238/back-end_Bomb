package com.taller.proye01.servicioIMP;

public class WindProviderException extends RuntimeException {

    public WindProviderException(String message) {
        super(message);
    }

    public WindProviderException(String message, Throwable cause) {
        super(message, cause);
    }
}
