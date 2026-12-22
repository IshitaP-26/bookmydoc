package com.bookmydoc.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {
    /** A Clock bean lets the server use the clinic's time zone, and lets tests fix "now". */
    @Bean
    Clock clock(@Value("${app.clinic-zone}") String zone) {
        return Clock.system(ZoneId.of(zone));
    }
}