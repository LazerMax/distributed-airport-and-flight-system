package edu.rutmiit.demo.airportdemorest.storage;

import edu.rutmiit.demo.flightapicontract.dto.AirportResponse;
import edu.rutmiit.demo.flightapicontract.dto.FlightResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class InMemoryStorage {
    public final Map<Long, AirportResponse> airports = new ConcurrentHashMap<>();
    public final Map<Long, FlightResponse> flights = new ConcurrentHashMap<>();

    public final AtomicLong airportSequence = new AtomicLong(0);
    public final AtomicLong flightSequence = new AtomicLong(0);

    @PostConstruct
    public void init() {

        AirportResponse airport1 = new AirportResponse(airportSequence.incrementAndGet(), "Шереметьево", "SVO");
        AirportResponse airport2 = new AirportResponse(airportSequence.incrementAndGet(), "Домодедово", "DME");
        airports.put(airport1.getId(), airport1);
        airports.put(airport2.getId(), airport2);

    
        long flightId1 = flightSequence.incrementAndGet();
        flights.put(flightId1, new FlightResponse(flightId1, "SU123", airport1, airport2, LocalDateTime.now(), LocalDateTime.now().plusHours(2)));

        long flightId2 = flightSequence.incrementAndGet();
        flights.put(flightId2, new FlightResponse(flightId2, "SU456", airport2, airport1, LocalDateTime.now(), LocalDateTime.now().plusHours(2)));
    }
}