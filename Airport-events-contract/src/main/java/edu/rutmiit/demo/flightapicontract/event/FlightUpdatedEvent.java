package edu.rutmiit.demo.flightapicontract.event;

import java.io.Serializable;
import java.time.LocalDateTime;

public record FlightUpdatedEvent(
        Long flightId,
        String flightNumber,
        LocalDateTime eventTimestamp
) implements Serializable {}
