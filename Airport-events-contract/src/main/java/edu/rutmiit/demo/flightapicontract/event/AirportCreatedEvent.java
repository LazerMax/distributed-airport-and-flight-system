package edu.rutmiit.demo.flightapicontract.event;
import java.io.Serializable;
import java.time.LocalDateTime;

public record AirportCreatedEvent(
        Long airportId,
        String name,
        String code,
        LocalDateTime eventTimestamp
        ) implements Serializable {}
