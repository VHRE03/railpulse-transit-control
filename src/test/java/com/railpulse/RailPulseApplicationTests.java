package com.railpulse;

import static org.assertj.core.api.Assertions.assertThat;

import com.railpulse.repository.CorridorRepository;
import com.railpulse.repository.DriverRepository;
import com.railpulse.repository.StationRepository;
import com.railpulse.repository.TrainRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Verifies that the clean base application starts without any Kafka
 * configuration and that the seeded network is present in H2.
 */
@SpringBootTest
class RailPulseApplicationTests {

    @Autowired
    private CorridorRepository corridorRepository;

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private TrainRepository trainRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Test
    void contextLoads() {
        // The base application must start with Kafka dependencies present but unused.
    }

    @Test
    void seededNetworkIsPresentInH2() {
        assertThat(corridorRepository.count()).isEqualTo(3);
        assertThat(stationRepository.count()).isEqualTo(9);
        assertThat(trainRepository.count()).isEqualTo(6);
        assertThat(driverRepository.count()).isEqualTo(8);
        assertThat(stationRepository.findByDisplayOnlineFalse())
                .extracting("stationId")
                .containsExactly("CENTRAL-OFFLINE");
    }
}
