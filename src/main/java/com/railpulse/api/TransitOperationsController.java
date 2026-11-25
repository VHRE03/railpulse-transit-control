package com.railpulse.api;

import com.railpulse.domain.SafetyAlertResponseDTO;
import com.railpulse.domain.StationResponseDTO;
import com.railpulse.domain.TrainResponseDTO;
import com.railpulse.service.StationDisplayGateway;
import com.railpulse.service.TransitQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Operational state queries for the control room. These endpoints read the
 * H2 state directly and will keep working unchanged once Kafka streaming is
 * added on top of the platform.
 */
@RestController
@RequestMapping("/api/v1/operations")
@Tag(name = "Transit Operations", description = "Operational state: trains, stations (LED displays) and safety alerts.")
public class TransitOperationsController {

    private final TransitQueryService transitQueryService;
    private final StationDisplayGateway stationDisplayGateway;

    public TransitOperationsController(TransitQueryService transitQueryService,
                                       StationDisplayGateway stationDisplayGateway) {
        this.transitQueryService = transitQueryService;
        this.stationDisplayGateway = stationDisplayGateway;
    }

    @GetMapping("/trains")
    @Operation(summary = "List trains",
            description = "Returns every train with its current telemetry. Optionally filter by corridor.")
    public ResponseEntity<List<TrainResponseDTO>> getTrains(
            @Parameter(description = "Optional corridor filter", example = "LINE-A-NORTHBOUND")
            @RequestParam(required = false) String corridorId) {
        List<TrainResponseDTO> trains = corridorId == null
                ? transitQueryService.getAllTrains()
                : transitQueryService.getTrainsByCorridor(corridorId);
        return ResponseEntity.ok(trains);
    }

    @GetMapping("/stations")
    @Operation(summary = "List stations",
            description = "Returns every station and the online/offline state of its LED display. "
                    + "Optionally filter by corridor.")
    public ResponseEntity<List<StationResponseDTO>> getStations(
            @Parameter(description = "Optional corridor filter", example = "EXPRESS-CORRIDOR-X")
            @RequestParam(required = false) String corridorId) {
        List<StationResponseDTO> stations = corridorId == null
                ? transitQueryService.getAllStations()
                : transitQueryService.getStationsByCorridor(corridorId);
        return ResponseEntity.ok(stations);
    }

    @GetMapping("/alerts")
    @Operation(summary = "List safety alerts",
            description = "Returns the safety alerts persisted by the safety control rules. Set activeOnly=true to "
                    + "list only unresolved alerts.")
    public ResponseEntity<List<SafetyAlertResponseDTO>> getAlerts(
            @Parameter(description = "Return only unresolved alerts")
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly) {
        List<SafetyAlertResponseDTO> alerts = activeOnly
                ? transitQueryService.getActiveSafetyAlerts()
                : transitQueryService.getAllSafetyAlerts();
        return ResponseEntity.ok(alerts);
    }

    @PatchMapping("/stations/{stationId}/display-status")
    @Operation(summary = "Toggle a station LED display",
            description = "Turns the LED display of a station online or offline. Turn CENTRAL-OFFLINE online to make "
                    + "advisories succeed, or take any station offline to exercise the retry logic planned for "
                    + "Inc 3.3 (@RetryableTopic + DLT).")
    public ResponseEntity<StationResponseDTO> setDisplayStatus(
            @Parameter(description = "Station identifier", example = "A-NB-ST01")
            @PathVariable String stationId,
            @Parameter(description = "true to turn the display online, false to take it offline")
            @RequestParam boolean online) {
        return ResponseEntity.ok(stationDisplayGateway.setDisplayOnline(stationId, online));
    }
}
