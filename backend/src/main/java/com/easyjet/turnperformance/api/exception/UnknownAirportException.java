package com.easyjet.turnperformance.api.exception;

public class UnknownAirportException extends RuntimeException {

    public UnknownAirportException(String message) {
        super(message);
    }
}
