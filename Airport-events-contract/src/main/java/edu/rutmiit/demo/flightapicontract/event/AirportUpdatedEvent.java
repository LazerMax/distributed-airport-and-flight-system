package edu.rutmiit.demo.flightapicontract.event;

import java.io.Serializable;
import java.time.LocalDateTime;

public record AirportUpdatedEvent(
        Long airportId,
        String name,
        String code,
        LocalDateTime eventTimestamp
) implements Serializable {}