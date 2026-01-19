package edu.rutmiit.demo.flightapicontract.event;

import java.io.Serializable;

public record FlightRatedEvent(
        Long flightId,
        Integer reliabilityScore,
        String verdict
) implements Serializable {}