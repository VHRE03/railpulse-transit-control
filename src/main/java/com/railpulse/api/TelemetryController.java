package com.railpulse.api;

import com.railpulse.domain.TrainResponseDTO;
import com.railpulse.domain.TrainTelemetryEvent;
import com.railpulse.domain.TelemetryBurstRequestDTO;
import com.railpulse.service.TelemetryIngestionService;
import com.railpulse.service.TransitQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Telemetry ingestion endpoints. Every publication point to the
 * {@code rail.train.telemetry} topic is marked with a
 * {@code // TODO [Kafka Inc X.Y]} comment inside the services.
 */
@RestController
@RequestMapping("/api/v1/telemetry")
@Tag(name = "Telemetry", description = "Train telemetry ingestion: structured readings, raw payloads and burst simulation.")
public class TelemetryController {

    private final TelemetryIngestionService telemetryIngestionService;
    private final TransitQueryService transitQueryService;

    public TelemetryController(TelemetryIngestionService telemetryIngestionService,
                               TransitQueryService transitQueryService) {
        this.telemetryIngestionService = telemetryIngestionService;
        this.transitQueryService = transitQueryService;
    }

    @PostMapping("/raw")
    @Operation(summary = "Ingest a raw telemetry payload",
            description = "Accepts an unparsed payload string for an existing train. The base project only validates "
                    + "the train and echoes the payload size; forwarding to rail.train.telemetry / rail.telemetry.dlt "
                    + "is a TODO (Inc 2.2).")
    public ResponseEntity<Map<String, Object>> ingestRawPayload(
            @Parameter(description = "Identifier of the reporting train", example = "SUBWAY-L1-01")
            @RequestParam String trainId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Raw payload as plain text or JSON")
            @RequestBody String payload) {
        return ResponseEntity.ok(telemetryIngestionService.processRawPayload(trainId, payload));
    }

    @PostMapping
    @Operation(summary = "Ingest one structured telemetry reading",
            description = "Updates the train state in H2, records a schedule audit entry, evaluates the safety rules "
                    + "and (for dwelling trains) pushes an arrival advisory to the station LED gateway. "
                    + "Returns the updated train state.")
    public ResponseEntity<TrainResponseDTO> ingestTelemetry(@Valid @RequestBody TrainTelemetryEvent event) {
        telemetryIngestionService.processTelemetry(event);
        return ResponseEntity.ok(transitQueryService.getTrain(event.trainId()));
    }

    @PostMapping("/simulate-burst")
    @Operation(summary = "Simulate a telemetry burst",
            description = "Generates N realistic readings for one train (occasionally with unsafe headways) to "
                    + "exercise producer batching (Inc 2.1/2.2) and Kafka Streams windowing (Inc 5.x). "
                    + "Returns a burst summary.")
    public ResponseEntity<Map<String, Object>> simulateBurst(@Valid @RequestBody TelemetryBurstRequestDTO request) {
        return ResponseEntity.ok(telemetryIngestionService.simulateBurst(request));
    }
}
