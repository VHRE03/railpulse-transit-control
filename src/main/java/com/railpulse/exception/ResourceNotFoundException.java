package com.railpulse.exception;

/** Thrown when a referenced resource (train, station, driver...) does not exist. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
