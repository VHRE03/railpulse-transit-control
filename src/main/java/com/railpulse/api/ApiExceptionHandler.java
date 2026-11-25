package com.railpulse.api;

import com.railpulse.exception.CrewHandoverException;
import com.railpulse.exception.ResourceNotFoundException;
import com.railpulse.exception.StationDisplayOfflineException;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Maps domain exceptions to consistent HTTP error responses. */
@RestControllerAdvice
public class ApiExceptionHandler {

    public record ApiError(int status, String error, String message, Instant timestamp) {
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError(404, "RESOURCE_NOT_FOUND", ex.getMessage(), Instant.now()));
    }

    @ExceptionHandler(CrewHandoverException.class)
    public ResponseEntity<ApiError> handleCrewHandover(CrewHandoverException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError(409, "CREW_HANDOVER_FAILED", ex.getMessage(), Instant.now()));
    }

    @ExceptionHandler(StationDisplayOfflineException.class)
    public ResponseEntity<ApiError> handleDisplayOffline(StationDisplayOfflineException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ApiError(503, "STATION_DISPLAY_OFFLINE", ex.getMessage(), Instant.now()));
    }
}
