package com.railpulse.api;

import com.railpulse.domain.CrewHandoverRequestDTO;
import com.railpulse.domain.DriverResponseDTO;
import com.railpulse.entity.DriverEntity;
import com.railpulse.service.CrewManagementService;
import com.railpulse.service.TransitQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Crew management endpoints. The publication of the {@code CrewShiftEvent}
 * to {@code rail.crew.shifts} after the transaction commits is a Kafka
 * increment (Inc 4.3, transactional outbox).
 */
@RestController
@RequestMapping("/api/v1/crew")
@Tag(name = "Crew Management", description = "Driver roster queries and transactional train handovers.")
public class CrewHandoverController {

    private final CrewManagementService crewManagementService;
    private final TransitQueryService transitQueryService;

    public CrewHandoverController(CrewManagementService crewManagementService,
                                  TransitQueryService transitQueryService) {
        this.crewManagementService = crewManagementService;
        this.transitQueryService = transitQueryService;
    }

    @PostMapping("/handover")
    @Operation(summary = "Perform a driver handover",
            description = "Transactional operation: detaches the outgoing driver, validates and assigns the incoming "
                    + "driver, and updates the train. Fails with HTTP 409 and rolls back everything when the incoming "
                    + "driver id is 'INVALID-DRIVER' (used to test rollback in Inc 4.3).")
    public ResponseEntity<Map<String, Object>> handover(@Valid @RequestBody CrewHandoverRequestDTO request) {
        DriverEntity incoming = crewManagementService.handover(request);
        return ResponseEntity.ok(Map.of(
                "status", "COMPLETED",
                "trainId", request.trainId(),
                "outgoingDriverId", request.outgoingDriverId(),
                "incomingDriverId", incoming.getDriverId(),
                "incomingDriverName", incoming.getFullName()));
    }

    @GetMapping("/drivers")
    @Operation(summary = "List registered drivers",
            description = "Returns every driver with duty status and train assignment. Optionally filter by duty state.")
    public ResponseEntity<List<DriverResponseDTO>> getDrivers(
            @Parameter(description = "Optional filter: only drivers currently on duty")
            @RequestParam(required = false) Boolean onDuty) {
        List<DriverResponseDTO> drivers;
        if (Boolean.TRUE.equals(onDuty)) {
            drivers = transitQueryService.getDriversOnDuty();
        } else if (Boolean.FALSE.equals(onDuty)) {
            drivers = transitQueryService.getAvailableReliefDrivers();
        } else {
            drivers = transitQueryService.getAllDrivers();
        }
        return ResponseEntity.ok(drivers);
    }
}
