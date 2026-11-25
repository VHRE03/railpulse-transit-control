package com.railpulse.domain;

/** REST output describing a station and the state of its LED display. */
public record StationResponseDTO(
        String stationId,
        String name,
        String corridorId,
        int sequenceOrder,
        double kilometerMarker,
        boolean displayOnline) {
}
