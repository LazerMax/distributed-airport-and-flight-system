package edu.rutmiit.demo.flightapicontract.event;

import java.io.Serializable;
import java.time.LocalDateTime;

public record AirportDeletedEvent(
        Long airportId,
        LocalDateTime eventTimestamp
) implements Serializable {}