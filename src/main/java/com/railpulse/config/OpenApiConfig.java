package com.railpulse.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** OpenAPI 3 metadata served by springdoc at /v3/api-docs and Swagger UI. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI railPulseOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("RailPulse Transit Control Platform API")
                        .description("REST API of the RailPulse transit control base project. Apache Kafka is "
                                + "implemented incrementally: every publication point to the rail.* topics is marked "
                                + "with a // TODO [Kafka Inc X.Y] comment in the source code.")
                        .version("v0.1.0-base")
                        .contact(new Contact()
                                .name("RailPulse Transit Operations")
                                .email("ops@railpulse.example")));
    }
}
