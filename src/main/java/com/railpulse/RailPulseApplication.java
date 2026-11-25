package com.railpulse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the RailPulse Transit Control Platform.
 *
 * <p>This is the clean base application: REST + JPA over in-memory H2.
 * Apache Kafka producers, consumers and streams topologies are added
 * incrementally; every publication point is marked with a
 * {@code // TODO [Kafka Inc X.Y]} comment.</p>
 */
@SpringBootApplication
public class RailPulseApplication {

    public static void main(String[] args) {
        SpringApplication.run(RailPulseApplication.class, args);
    }
}
