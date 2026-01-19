package edu.rutmiit.demo.flightapicontract.event;

import java.io.Serializable;
import java.time.LocalDateTime;

public record FlightCreatedEvent(
        Long flightId,
        String flightNumber,
        Long departureAirportId,
        Long arrivalAirportId,
        LocalDateTime departureTime,
        LocalDateTime arrivalTime,
        LocalDateTime eventTimestamp
) implements Serializable {}