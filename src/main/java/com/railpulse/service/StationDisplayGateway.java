package com.railpulse.service;

import com.railpulse.domain.PassengerAdvisoryEvent;
import com.railpulse.domain.StationResponseDTO;
import com.railpulse.entity.StationEntity;
import com.railpulse.exception.ResourceNotFoundException;
import com.railpulse.exception.StationDisplayOfflineException;
import com.railpulse.mapper.TransitMapper;
import com.railpulse.repository.StationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Simulates the physical LED displays of the stations. Any failure raised here
 * (offline display) is intentionally left unhandled so the retry behaviour
 * ({@code @RetryableTopic} + DLT) can be exercised in Inc 3.3.
 */
@Service
public class StationDisplayGateway {

    private static final Logger log = LoggerFactory.getLogger(StationDisplayGateway.class);

    private final StationRepository stationRepository;
    private final TransitMapper transitMapper;

    public StationDisplayGateway(StationRepository stationRepository, TransitMapper transitMapper) {
        this.stationRepository = stationRepository;
        this.transitMapper = transitMapper;
    }

    /**
     * Renders a passenger advisory on the LED display of the target station.
     *
     * @throws ResourceNotFoundException     if the station does not exist
     * @throws StationDisplayOfflineException if the display is offline
     */
    public void broadcastArrivalAdvisory(PassengerAdvisoryEvent advisory) {
        StationEntity station = stationRepository.findById(advisory.stationId())
                .orElseThrow(() -> new ResourceNotFoundException("Station not found: " + advisory.stationId()));
        if (!station.isDisplayOnline() || station.getStationId().contains("OFFLINE")) {
            throw new StationDisplayOfflineException("LED display offline for station " + station.getStationId());
        }
        log.info("[LED {}] {}", station.getStationId(), advisory.displayMessage());
    }

    /**
     * Turns the LED display of a station online or offline. Used by the
     * operations REST API to simulate display outages before exercising
     * retries in Inc 3.3.
     */
    public StationResponseDTO setDisplayOnline(String stationId, boolean online) {
        StationEntity station = stationRepository.findById(stationId)
                .orElseThrow(() -> new ResourceNotFoundException("Station not found: " + stationId));
        station.setDisplayOnline(online);
        StationEntity saved = stationRepository.save(station);
        log.info("Station {} display toggled {}", stationId, online ? "ONLINE" : "OFFLINE");
        return transitMapper.toStationResponse(saved);
    }
}
