package com.railpulse.config;

import com.railpulse.domain.TrainStatus;
import com.railpulse.domain.TrainType;
import com.railpulse.entity.CorridorEntity;
import com.railpulse.entity.DriverEntity;
import com.railpulse.entity.StationEntity;
import com.railpulse.entity.TrainEntity;
import com.railpulse.repository.CorridorRepository;
import com.railpulse.repository.DriverRepository;
import com.railpulse.repository.StationRepository;
import com.railpulse.repository.TrainRepository;
import java.time.Duration;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Seeds the in-memory H2 database with a small but realistic rail network on
 * every application start: 3 corridors, 9 stations (one with its LED display
 * offline), 6 active trains and 8 drivers (6 assigned, 2 relief).
 */
@Configuration
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final CorridorRepository corridorRepository;
    private final StationRepository stationRepository;
    private final TrainRepository trainRepository;
    private final DriverRepository driverRepository;

    public DataSeeder(CorridorRepository corridorRepository,
                      StationRepository stationRepository,
                      TrainRepository trainRepository,
                      DriverRepository driverRepository) {
        this.corridorRepository = corridorRepository;
        this.stationRepository = stationRepository;
        this.trainRepository = trainRepository;
        this.driverRepository = driverRepository;
    }

    @Bean
    CommandLineRunner seedRailNetwork() {
        return args -> {
            if (trainRepository.count() > 0) {
                log.info("RailPulse network already seeded - skipping seed");
                return;
            }
            seedCorridors();
            seedStations();
            seedDrivers();
            seedTrains();
            log.info("RailPulse network seeded: {} corridors, {} stations, {} trains, {} drivers",
                    corridorRepository.count(), stationRepository.count(),
                    trainRepository.count(), driverRepository.count());
        };
    }

    private void seedCorridors() {
        corridorRepository.save(new CorridorEntity("LINE-A-NORTHBOUND", "Line A - Northbound Subway", TrainType.SUBWAY, 80.0, true));
        corridorRepository.save(new CorridorEntity("ELEVATED-RING-01", "Elevated Ring Line 01", TrainType.ELEVATED, 90.0, true));
        corridorRepository.save(new CorridorEntity("EXPRESS-CORRIDOR-X", "Express Corridor X", TrainType.EXPRESS, 160.0, true));
    }

    private void seedStations() {
        // Line A - Northbound (subway)
        stationRepository.save(new StationEntity("A-NB-ST01", "Harbor Terminal", "LINE-A-NORTHBOUND", 1, 0.0, true));
        stationRepository.save(new StationEntity("A-NB-ST02", "Harbor View", "LINE-A-NORTHBOUND", 2, 2.4, true));
        stationRepository.save(new StationEntity("A-NB-ST03", "University Central", "LINE-A-NORTHBOUND", 3, 5.1, true));
        // Elevated Ring 01
        stationRepository.save(new StationEntity("RING-01-ST01", "Ring Gate", "ELEVATED-RING-01", 1, 0.0, true));
        stationRepository.save(new StationEntity("RING-01-ST02", "Old Mill", "ELEVATED-RING-01", 2, 1.8, true));
        stationRepository.save(new StationEntity("RING-01-ST03", "Riverside Exchange", "ELEVATED-RING-01", 3, 3.6, true));
        // Express Corridor X (includes the offline display station used for retry testing)
        stationRepository.save(new StationEntity("EXP-X-ST01", "Airport Express Terminal", "EXPRESS-CORRIDOR-X", 1, 0.0, true));
        stationRepository.save(new StationEntity("EXP-X-ST02", "Business District South", "EXPRESS-CORRIDOR-X", 2, 7.5, true));
        stationRepository.save(new StationEntity("CENTRAL-OFFLINE", "Central Station (Offline Display)", "EXPRESS-CORRIDOR-X", 3, 12.9, false));
    }

    private void seedDrivers() {
        Instant now = Instant.now();
        // Six drivers currently assigned to a train and on duty.
        driverRepository.save(new DriverEntity("DR-001", "Marcus Reed", "RAIL-A", "SUBWAY-L1-01", true, now.minus(Duration.ofHours(3))));
        driverRepository.save(new DriverEntity("DR-002", "Elena Vasquez", "RAIL-A", "SUBWAY-L1-02", true, now.minus(Duration.ofHours(2))));
        driverRepository.save(new DriverEntity("DR-003", "Priya Natarajan", "RAIL-B", "ELEV-R1-01", true, now.minus(Duration.ofHours(4))));
        driverRepository.save(new DriverEntity("DR-004", "Tomasz Kowalski", "RAIL-B", "ELEV-R1-02", true, now.minus(Duration.ofHours(1))));
        driverRepository.save(new DriverEntity("DR-005", "Diego Fernandez", "RAIL-X", "EXP-X-01", true, now.minus(Duration.ofHours(5))));
        driverRepository.save(new DriverEntity("DR-006", "Aisha Bello", "RAIL-X", "EXP-X-02", true, now.minus(Duration.ofHours(2))));
        // Two relief drivers available at stations (not on duty, no train assigned).
        driverRepository.save(new DriverEntity("DR-007", "Samuel Ortiz", "RAIL-A", null, false, null));
        driverRepository.save(new DriverEntity("DR-008", "Hannah Kim", "RAIL-B", null, false, null));
    }

    private void seedTrains() {
        Instant now = Instant.now();
        // Line A - Northbound (subway)
        TrainEntity subway1 = new TrainEntity();
        subway1.setTrainId("SUBWAY-L1-01");
        subway1.setTrainType(TrainType.SUBWAY);
        subway1.setCorridorId("LINE-A-NORTHBOUND");
        subway1.setCurrentStationId("A-NB-ST01");
        subway1.setNextStationId("A-NB-ST02");
        subway1.setCurrentDriverId("DR-001");
        subway1.setCurrentSpeedKmh(62.5);
        subway1.setDistanceToFrontTrainMeters(480.5);
        subway1.setStatus(TrainStatus.RUNNING);
        subway1.setLastUpdated(now);
        trainRepository.save(subway1);

        TrainEntity subway2 = new TrainEntity();
        subway2.setTrainId("SUBWAY-L1-02");
        subway2.setTrainType(TrainType.SUBWAY);
        subway2.setCorridorId("LINE-A-NORTHBOUND");
        subway2.setCurrentStationId("A-NB-ST02");
        subway2.setNextStationId("A-NB-ST03");
        subway2.setCurrentDriverId("DR-002");
        subway2.setCurrentSpeedKmh(58.0);
        subway2.setDistanceToFrontTrainMeters(310.0);
        subway2.setStatus(TrainStatus.RUNNING);
        subway2.setLastUpdated(now);
        trainRepository.save(subway2);

        // Elevated Ring 01
        TrainEntity elev1 = new TrainEntity();
        elev1.setTrainId("ELEV-R1-01");
        elev1.setTrainType(TrainType.ELEVATED);
        elev1.setCorridorId("ELEVATED-RING-01");
        elev1.setCurrentStationId("RING-01-ST01");
        elev1.setNextStationId("RING-01-ST02");
        elev1.setCurrentDriverId("DR-003");
        elev1.setCurrentSpeedKmh(71.0);
        elev1.setDistanceToFrontTrainMeters(260.0);
        elev1.setStatus(TrainStatus.RUNNING);
        elev1.setLastUpdated(now);
        trainRepository.save(elev1);

        TrainEntity elev2 = new TrainEntity();
        elev2.setTrainId("ELEV-R1-02");
        elev2.setTrainType(TrainType.ELEVATED);
        elev2.setCorridorId("ELEVATED-RING-01");
        elev2.setCurrentStationId("RING-01-ST02");
        elev2.setNextStationId("RING-01-ST03");
        elev2.setCurrentDriverId("DR-004");
        elev2.setCurrentSpeedKmh(66.5);
        elev2.setDistanceToFrontTrainMeters(540.0);
        elev2.setStatus(TrainStatus.RUNNING);
        elev2.setLastUpdated(now);
        trainRepository.save(elev2);

        // Express Corridor X
        TrainEntity exp1 = new TrainEntity();
        exp1.setTrainId("EXP-X-01");
        exp1.setTrainType(TrainType.EXPRESS);
        exp1.setCorridorId("EXPRESS-CORRIDOR-X");
        exp1.setCurrentStationId("EXP-X-ST01");
        exp1.setNextStationId("EXP-X-ST02");
        exp1.setCurrentDriverId("DR-005");
        exp1.setCurrentSpeedKmh(142.0);
        exp1.setDistanceToFrontTrainMeters(890.0);
        exp1.setStatus(TrainStatus.RUNNING);
        exp1.setLastUpdated(now);
        trainRepository.save(exp1);

        TrainEntity exp2 = new TrainEntity();
        exp2.setTrainId("EXP-X-02");
        exp2.setTrainType(TrainType.EXPRESS);
        exp2.setCorridorId("EXPRESS-CORRIDOR-X");
        exp2.setCurrentStationId("EXP-X-ST02");
        exp2.setNextStationId("CENTRAL-OFFLINE");
        exp2.setCurrentDriverId("DR-006");
        exp2.setCurrentSpeedKmh(138.5);
        exp2.setDistanceToFrontTrainMeters(760.0);
        exp2.setStatus(TrainStatus.RUNNING);
        exp2.setLastUpdated(now);
        trainRepository.save(exp2);
    }
}
