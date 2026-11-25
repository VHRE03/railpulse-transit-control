package com.railpulse.exception;

/**
 * Thrown by the {@code StationDisplayGateway} when the LED display of a
 * station is offline. Deliberately used to exercise the retry behaviour
 * ({@code @RetryableTopic} + DLT) that will be implemented in Inc 3.3.
 */
public class StationDisplayOfflineException extends RuntimeException {

    public StationDisplayOfflineException(String message) {
        super(message);
    }
}
