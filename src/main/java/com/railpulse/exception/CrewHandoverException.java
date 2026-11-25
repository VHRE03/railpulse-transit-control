package com.railpulse.exception;

/**
 * Thrown when a crew handover violates a business rule. Being a
 * {@link RuntimeException}, it forces the {@code @Transactional} handover to
 * roll back every change performed so far (exercised in Inc 4.3).
 */
public class CrewHandoverException extends RuntimeException {

    public CrewHandoverException(String message) {
        super(message);
    }
}
